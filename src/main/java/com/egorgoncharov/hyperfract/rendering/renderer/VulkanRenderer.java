package com.egorgoncharov.hyperfract.rendering.renderer;

import com.egorgoncharov.hyperfract.compatibility.OperatingSystem;
import com.egorgoncharov.hyperfract.compatibility.OsVersion;
import com.egorgoncharov.hyperfract.exception.RendererException;
import com.egorgoncharov.hyperfract.injection.annotation.InjectGlfwPointer;
import com.egorgoncharov.hyperfract.injection.annotation.PlatformSupport;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import com.egorgoncharov.hyperfract.rendering.writer.Std140BytesWriter;
import com.egorgoncharov.hyperfract.window.GlfwPointer;
import lombok.extern.slf4j.Slf4j;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFWVulkan;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.concurrent.atomic.AtomicReference;

import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.glfw.GLFW.glfwSetFramebufferSizeCallback;
import static org.lwjgl.glfw.GLFWVulkan.glfwCreateWindowSurface;
import static org.lwjgl.vulkan.EXTDebugUtils.*;
import static org.lwjgl.vulkan.KHRPortabilityEnumeration.VK_INSTANCE_CREATE_ENUMERATE_PORTABILITY_BIT_KHR;
import static org.lwjgl.vulkan.KHRPortabilityEnumeration.VK_KHR_PORTABILITY_ENUMERATION_EXTENSION_NAME;
import static org.lwjgl.vulkan.KHRSurface.*;
import static org.lwjgl.vulkan.KHRSwapchain.*;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK14.VK_API_VERSION_1_4;

@Slf4j
@com.egorgoncharov.hyperfract.injection.annotation.Renderer
@PlatformSupport(os = OperatingSystem.OSX, minOsVersion = OsVersion.MACOS_MONTEREY)
@PlatformSupport(os = OperatingSystem.WINDOWS, minOsVersion = OsVersion.WIN_10)
@PlatformSupport(os = OperatingSystem.LINUX, minOsVersion = OsVersion.LINUX_5_15)
public class VulkanRenderer implements Renderer {
    protected static final int UBO_CAPACITY_BYTES = 65_536; // 64 KB guaranteed minimum UBO range
    protected static final String VALIDATION_LAYER = "VK_LAYER_KHRONOS_validation";

    @InjectGlfwPointer
    protected GlfwPointer glfwPointer;

    protected VkInstance instance;
    protected long debugMessenger = VK_NULL_HANDLE;
    protected long surface = VK_NULL_HANDLE;
    protected VkPhysicalDevice physicalDevice;
    protected VkDevice device;
    protected VkQueue graphicsQueue;
    protected int queueFamilyIndex;

    protected long swapchain = VK_NULL_HANDLE;
    protected int swapchainFormat;
    protected int width;
    protected int height;
    protected long[] imageViews;
    protected long renderPass = VK_NULL_HANDLE;
    protected long[] framebuffers;

    // Persistently mapped UBO + Descriptor Set
    protected long uboBuffer = VK_NULL_HANDLE;
    protected long uboMemory = VK_NULL_HANDLE;
    protected ByteBuffer mappedUbo;
    protected Std140BytesWriter uboWriter;
    protected long descriptorSetLayout = VK_NULL_HANDLE;
    protected long descriptorPool = VK_NULL_HANDLE;
    protected long descriptorSet = VK_NULL_HANDLE;

    // Pipeline (swapped on acknowledge)
    protected long pipelineLayout = VK_NULL_HANDLE;
    protected long graphicsPipeline = VK_NULL_HANDLE;

    protected long commandPool = VK_NULL_HANDLE;
    protected VkCommandBuffer commandBuffer;
    protected long[] renderFinishedSems;
    protected long imageAvailableSem = VK_NULL_HANDLE;
    protected long inFlightFence = VK_NULL_HANDLE;

    protected final AtomicReference<ViewState> lastRenderedState = new AtomicReference<>();
    protected final double startTime = glfwGetTime();

    @Override
    public void init() throws RendererException {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            if (!GLFWVulkan.glfwVulkanSupported()) throw new RendererException("Vulkan is not supported on this host environment (no Vulkan loader/ICD found)");
            PointerBuffer glfwExtensions = GLFWVulkan.glfwGetRequiredInstanceExtensions();
            if (glfwExtensions == null) throw new RendererException("GLFW failed to find required Vulkan instance extensions (no Vulkan-capable GPU driver)");
            boolean enableValidation = isValidationLayerSupported(stack);
            createInstance(stack, enableValidation);
            if (enableValidation) setupDebugMessenger(stack);
            createSurface(stack);
            pickPhysicalDevice(stack);
            createLogicalDevice(stack);
            createSwapchainAndViews(stack);
            createRenderPass(stack);
            createFramebuffers(stack);
            createUboAndDescriptors(stack);
            createCommandAndSyncObjects(stack);
            glfwSetFramebufferSizeCallback(glfwPointer.pointer(), (_, w, h) -> {
                if (w > 0 && h > 0) {
                    recreateSwapchain();
                    ViewState prev = lastRenderedState.get();
                    if (prev != null) {
                        try {
                            render(prev);
                        } catch (RendererException ignored) {
                        }
                    }
                }
            });
            log.info("VulkanRenderer initialized ({}x{}, validation={})", width, height, enableValidation);
        } catch (Exception e) {
            throw new RendererException("Failed to initialize VulkanRenderer: " + e.getMessage());
        }
    }

    @Override
    public void acknowledge(ShaderList shaders) throws RendererException {
        vkDeviceWaitIdle(device);
        destroyPipeline();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long vertModule = loadShaderModule(stack, shaders, ShaderType.VERTEX);
            long fragModule = loadShaderModule(stack, shaders, ShaderType.FRAGMENT);
            VkPipelineShaderStageCreateInfo.Buffer stages = VkPipelineShaderStageCreateInfo.calloc(2, stack);
            stages.get(0)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO)
                    .stage(VK_SHADER_STAGE_VERTEX_BIT).module(vertModule).pName(stack.UTF8("main"));
            stages.get(1)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO)
                    .stage(VK_SHADER_STAGE_FRAGMENT_BIT).module(fragModule).pName(stack.UTF8("main"));
            VkPipelineVertexInputStateCreateInfo vertexInput = VkPipelineVertexInputStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_VERTEX_INPUT_STATE_CREATE_INFO);
            VkPipelineInputAssemblyStateCreateInfo inputAssembly = VkPipelineInputAssemblyStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_INPUT_ASSEMBLY_STATE_CREATE_INFO)
                    .topology(VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST);
            VkPipelineViewportStateCreateInfo viewportState = VkPipelineViewportStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_VIEWPORT_STATE_CREATE_INFO)
                    .viewportCount(1).scissorCount(1);
            VkPipelineDynamicStateCreateInfo dynamicState = VkPipelineDynamicStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_DYNAMIC_STATE_CREATE_INFO)
                    .pDynamicStates(stack.ints(VK_DYNAMIC_STATE_VIEWPORT, VK_DYNAMIC_STATE_SCISSOR));
            VkPipelineRasterizationStateCreateInfo rasterizer = VkPipelineRasterizationStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_RASTERIZATION_STATE_CREATE_INFO)
                    .polygonMode(VK_POLYGON_MODE_FILL).lineWidth(1.0f)
                    .cullMode(VK_CULL_MODE_NONE);
            VkPipelineMultisampleStateCreateInfo multisampling = VkPipelineMultisampleStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_MULTISAMPLE_STATE_CREATE_INFO)
                    .rasterizationSamples(VK_SAMPLE_COUNT_1_BIT);
            VkPipelineColorBlendAttachmentState.Buffer colorBlendAtt = VkPipelineColorBlendAttachmentState.calloc(1, stack)
                    .colorWriteMask(VK_COLOR_COMPONENT_R_BIT | VK_COLOR_COMPONENT_G_BIT | VK_COLOR_COMPONENT_B_BIT | VK_COLOR_COMPONENT_A_BIT);
            VkPipelineColorBlendStateCreateInfo colorBlending = VkPipelineColorBlendStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_COLOR_BLEND_STATE_CREATE_INFO)
                    .pAttachments(colorBlendAtt);
            VkPipelineLayoutCreateInfo layoutInfo = VkPipelineLayoutCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_LAYOUT_CREATE_INFO)
                    .pSetLayouts(stack.longs(descriptorSetLayout));
            LongBuffer pLayout = stack.mallocLong(1);
            checkVk(vkCreatePipelineLayout(device, layoutInfo, null, pLayout), "vkCreatePipelineLayout");
            pipelineLayout = pLayout.get(0);
            VkGraphicsPipelineCreateInfo.Buffer pipelineInfo = VkGraphicsPipelineCreateInfo.calloc(1, stack)
                    .sType(VK_STRUCTURE_TYPE_GRAPHICS_PIPELINE_CREATE_INFO)
                    .pStages(stages)
                    .pVertexInputState(vertexInput)
                    .pInputAssemblyState(inputAssembly)
                    .pViewportState(viewportState)
                    .pDynamicState(dynamicState)
                    .pRasterizationState(rasterizer)
                    .pMultisampleState(multisampling)
                    .pColorBlendState(colorBlending)
                    .layout(pipelineLayout)
                    .renderPass(renderPass)
                    .subpass(0);
            LongBuffer pPipeline = stack.mallocLong(1);
            checkVk(vkCreateGraphicsPipelines(device, VK_NULL_HANDLE, pipelineInfo, null, pPipeline), "vkCreateGraphicsPipelines");
            graphicsPipeline = pPipeline.get(0);
            vkDestroyShaderModule(device, vertModule, null);
            vkDestroyShaderModule(device, fragModule, null);
            log.info("Graphics pipeline compiled and bound for {} shader(s)", shaders.size());
        } catch (Exception e) {
            throw new RendererException("Failed to build graphics pipeline: " + e.getMessage());
        }
    }

    @Override
    public void render(ViewState state) throws RendererException {
        if (graphicsPipeline == VK_NULL_HANDLE || state == null) return;
        lastRenderedState.set(state);
        try (MemoryStack frameStack = MemoryStack.stackPush()) {
            LongBuffer pFence = frameStack.longs(inFlightFence);
            vkWaitForFences(device, pFence, true, Long.MAX_VALUE);
            IntBuffer pImageIndex = frameStack.mallocInt(1);
            int acquireRes = vkAcquireNextImageKHR(device, swapchain, Long.MAX_VALUE, imageAvailableSem, VK_NULL_HANDLE, pImageIndex);
            if (acquireRes == VK_ERROR_OUT_OF_DATE_KHR) {
                recreateSwapchain();
                return;
            }
            vkResetFences(device, pFence);
            uboWriter.reset();
            uboWriter.putVec2((float) width, (float) height)
                    .putFloat((float) (glfwGetTime() - startTime))
                    .putFloat(0.0f);
            state.dumpBytes(uboWriter);
            vkResetCommandBuffer(commandBuffer, 0);
            VkCommandBufferBeginInfo beginInfo = VkCommandBufferBeginInfo.calloc(frameStack)
                    .sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO);
            vkBeginCommandBuffer(commandBuffer, beginInfo);
            VkClearValue.Buffer clearColor = VkClearValue.calloc(1, frameStack);
            clearColor.color()
                    .float32(0, 0.0f)
                    .float32(1, 0.0f)
                    .float32(2, 0.0f)
                    .float32(3, 1.0f);
            VkRenderPassBeginInfo rpBegin = VkRenderPassBeginInfo.calloc(frameStack)
                    .sType(VK_STRUCTURE_TYPE_RENDER_PASS_BEGIN_INFO)
                    .renderPass(renderPass)
                    .framebuffer(framebuffers[pImageIndex.get(0)])
                    .pClearValues(clearColor);
            rpBegin.renderArea()
                    .offset()
                    .set(0, 0);
            rpBegin.renderArea()
                    .extent()
                    .set(width, height);
            vkCmdBeginRenderPass(commandBuffer, rpBegin, VK_SUBPASS_CONTENTS_INLINE);
            vkCmdBindPipeline(commandBuffer, VK_PIPELINE_BIND_POINT_GRAPHICS, graphicsPipeline);
            VkViewport.Buffer viewport = VkViewport.calloc(1, frameStack)
                    .x(0)
                    .y(0)
                    .width(width)
                    .height(height)
                    .minDepth(0f)
                    .maxDepth(1f);
            VkRect2D.Buffer scissor = VkRect2D.calloc(1, frameStack);
            scissor.offset()
                    .set(0, 0);
            scissor.extent()
                    .set(width, height);
            vkCmdSetViewport(commandBuffer, 0, viewport);
            vkCmdSetScissor(commandBuffer, 0, scissor);
            vkCmdBindDescriptorSets(commandBuffer, VK_PIPELINE_BIND_POINT_GRAPHICS, pipelineLayout, 0, frameStack.longs(descriptorSet), null);
            vkCmdDraw(commandBuffer, 3, 1, 0, 0);
            vkCmdEndRenderPass(commandBuffer);
            vkEndCommandBuffer(commandBuffer);
            int imageIndex = pImageIndex.get(0);
            long renderFinishedSem = renderFinishedSems[imageIndex];
            VkSubmitInfo submitInfo = VkSubmitInfo.calloc(frameStack)
                    .sType(VK_STRUCTURE_TYPE_SUBMIT_INFO)
                    .waitSemaphoreCount(1)
                    .pWaitSemaphores(frameStack.longs(imageAvailableSem))
                    .pWaitDstStageMask(frameStack.ints(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT))
                    .pCommandBuffers(frameStack.pointers(commandBuffer))
                    .pSignalSemaphores(frameStack.longs(renderFinishedSem));
            vkQueueSubmit(graphicsQueue, submitInfo, inFlightFence);
            VkPresentInfoKHR presentInfo = VkPresentInfoKHR.calloc(frameStack)
                    .sType(VK_STRUCTURE_TYPE_PRESENT_INFO_KHR)
                    .pWaitSemaphores(frameStack.longs(renderFinishedSem))
                    .swapchainCount(1)
                    .pSwapchains(frameStack.longs(swapchain))
                    .pImageIndices(pImageIndex);
            int presentRes = vkQueuePresentKHR(graphicsQueue, presentInfo);
            if (presentRes == VK_ERROR_OUT_OF_DATE_KHR || presentRes == VK_SUBOPTIMAL_KHR) recreateSwapchain();
        }
    }

    @Override
    public void destroy() {
        if (device == null) return;
        vkDeviceWaitIdle(device);
        destroyPipeline();
        if (imageAvailableSem != VK_NULL_HANDLE) vkDestroySemaphore(device, imageAvailableSem, null);
        for (long sem : renderFinishedSems) vkDestroySemaphore(device, sem, null);
        if (inFlightFence != VK_NULL_HANDLE) vkDestroyFence(device, inFlightFence, null);
        if (commandPool != VK_NULL_HANDLE) vkDestroyCommandPool(device, commandPool, null);
        if (descriptorPool != VK_NULL_HANDLE) vkDestroyDescriptorPool(device, descriptorPool, null);
        if (descriptorSetLayout != VK_NULL_HANDLE) vkDestroyDescriptorSetLayout(device, descriptorSetLayout, null);
        if (uboBuffer != VK_NULL_HANDLE) {
            vkUnmapMemory(device, uboMemory);
            vkDestroyBuffer(device, uboBuffer, null);
            vkFreeMemory(device, uboMemory, null);
        }
        destroySwapchainObjects();
        if (renderPass != VK_NULL_HANDLE) vkDestroyRenderPass(device, renderPass, null);
        vkDestroyDevice(device, null);
        if (debugMessenger != VK_NULL_HANDLE) vkDestroyDebugUtilsMessengerEXT(instance, debugMessenger, null);
        if (surface != VK_NULL_HANDLE) vkDestroySurfaceKHR(instance, surface, null);
        if (instance != null) vkDestroyInstance(instance, null);
        log.info("VulkanRenderer destroyed cleanly");
    }

    private void createInstance(MemoryStack stack, boolean enableValidation) {
        VkApplicationInfo appInfo = VkApplicationInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_APPLICATION_INFO)
                .pApplicationName(stack.UTF8("Hyperfract"))
                .apiVersion(VK_API_VERSION_1_4);

        IntBuffer extCount = stack.mallocInt(1);
        vkEnumerateInstanceExtensionProperties((ByteBuffer) null, extCount, null);
        VkExtensionProperties.Buffer availableExts = VkExtensionProperties.malloc(extCount.get(0), stack);
        vkEnumerateInstanceExtensionProperties((ByteBuffer) null, extCount, availableExts);
        boolean hasPortabilityEnum = false;
        for (int i = 0; i < availableExts.capacity(); i++) {
            if (VK_KHR_PORTABILITY_ENUMERATION_EXTENSION_NAME.equals(availableExts.get(i).extensionNameString())) {
                hasPortabilityEnum = true;
                break;
            }
        }
        PointerBuffer glfwExtensions = GLFWVulkan.glfwGetRequiredInstanceExtensions();
        int extraExtensions = (hasPortabilityEnum ? 1 : 0) + (enableValidation ? 1 : 0);
        PointerBuffer extensions = stack.mallocPointer(glfwExtensions.remaining() + extraExtensions);
        extensions.put(glfwExtensions);
        if (hasPortabilityEnum) extensions.put(stack.UTF8(VK_KHR_PORTABILITY_ENUMERATION_EXTENSION_NAME));
        if (enableValidation) extensions.put(stack.UTF8(VK_EXT_DEBUG_UTILS_EXTENSION_NAME));
        extensions.flip();
        VkInstanceCreateInfo instInfo = VkInstanceCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO)
                .pApplicationInfo(appInfo)
                .ppEnabledExtensionNames(extensions)
                .flags(hasPortabilityEnum ? VK_INSTANCE_CREATE_ENUMERATE_PORTABILITY_BIT_KHR : 0);
        if (enableValidation) instInfo.ppEnabledLayerNames(stack.pointers(stack.UTF8(VALIDATION_LAYER)));
        PointerBuffer pInst = stack.mallocPointer(1);
        checkVk(vkCreateInstance(instInfo, null, pInst), "vkCreateInstance");
        instance = new VkInstance(pInst.get(0), instInfo);
    }


    private void setupDebugMessenger(MemoryStack stack) {
        VkDebugUtilsMessengerCreateInfoEXT info = VkDebugUtilsMessengerCreateInfoEXT.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_DEBUG_UTILS_MESSENGER_CREATE_INFO_EXT)
                .messageSeverity(VK_DEBUG_UTILS_MESSAGE_SEVERITY_WARNING_BIT_EXT | VK_DEBUG_UTILS_MESSAGE_SEVERITY_ERROR_BIT_EXT)
                .messageType(VK_DEBUG_UTILS_MESSAGE_TYPE_GENERAL_BIT_EXT | VK_DEBUG_UTILS_MESSAGE_TYPE_VALIDATION_BIT_EXT | VK_DEBUG_UTILS_MESSAGE_TYPE_PERFORMANCE_BIT_EXT)
                .pfnUserCallback((severity, _, pData, _) -> {
                    String msg = VkDebugUtilsMessengerCallbackDataEXT.create(pData).pMessageString();
                    if ((severity & VK_DEBUG_UTILS_MESSAGE_SEVERITY_ERROR_BIT_EXT) != 0) log.error("[Vulkan] {}", msg);
                    else log.warn("[Vulkan] {}", msg);
                    return VK_FALSE;
                });
        LongBuffer pMessenger = stack.mallocLong(1);
        if (vkCreateDebugUtilsMessengerEXT(instance, info, null, pMessenger) == VK_SUCCESS) {
            debugMessenger = pMessenger.get(0);
        }
    }

    private boolean isValidationLayerSupported(MemoryStack stack) {
        IntBuffer count = stack.mallocInt(1);
        vkEnumerateInstanceLayerProperties(count, null);
        VkLayerProperties.Buffer layers = VkLayerProperties.calloc(count.get(0), stack);
        vkEnumerateInstanceLayerProperties(count, layers);
        for (VkLayerProperties layer : layers) {
            if (VALIDATION_LAYER.equals(layer.layerNameString())) return true;
        }
        return false;
    }

    private void createSurface(MemoryStack stack) {
        LongBuffer pSurface = stack.mallocLong(1);
        checkVk(glfwCreateWindowSurface(instance, glfwPointer.pointer(), null, pSurface), "glfwCreateWindowSurface");
        surface = pSurface.get(0);
    }

    private void pickPhysicalDevice(MemoryStack stack) {
        IntBuffer count = stack.mallocInt(1);
        vkEnumeratePhysicalDevices(instance, count, null);
        PointerBuffer devs = stack.mallocPointer(count.get(0));
        vkEnumeratePhysicalDevices(instance, count, devs);
        physicalDevice = new VkPhysicalDevice(devs.get(0), instance);
        IntBuffer qCount = stack.mallocInt(1);
        vkGetPhysicalDeviceQueueFamilyProperties(physicalDevice, qCount, null);
        VkQueueFamilyProperties.Buffer qProps = VkQueueFamilyProperties.calloc(qCount.get(0), stack);
        vkGetPhysicalDeviceQueueFamilyProperties(physicalDevice, qCount, qProps);
        IntBuffer supported = stack.mallocInt(1);
        for (int i = 0; i < qProps.capacity(); i++) {
            vkGetPhysicalDeviceSurfaceSupportKHR(physicalDevice, i, surface, supported);
            if ((qProps.get(i).queueFlags() & VK_QUEUE_GRAPHICS_BIT) != 0 && supported.get(0) == VK_TRUE) {
                queueFamilyIndex = i;
                break;
            }
        }
    }

    private void createLogicalDevice(MemoryStack stack) {
        VkDeviceQueueCreateInfo.Buffer queueInfo = VkDeviceQueueCreateInfo.calloc(1, stack)
                .sType(VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO)
                .queueFamilyIndex(queueFamilyIndex)
                .pQueuePriorities(stack.floats(1.0f));
        boolean isMac = System.getProperty("os.name").toLowerCase().contains("mac");
        PointerBuffer extensions = stack.mallocPointer(isMac ? 2 : 1);
        extensions.put(stack.UTF8(VK_KHR_SWAPCHAIN_EXTENSION_NAME));
        if (isMac) extensions.put(stack.UTF8("VK_KHR_portability_subset"));
        extensions.flip();
        VkDeviceCreateInfo devInfo = VkDeviceCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_DEVICE_CREATE_INFO)
                .pQueueCreateInfos(queueInfo)
                .ppEnabledExtensionNames(extensions);
        PointerBuffer pDev = stack.mallocPointer(1);
        checkVk(vkCreateDevice(physicalDevice, devInfo, null, pDev), "vkCreateDevice");
        device = new VkDevice(pDev.get(0), physicalDevice, devInfo);
        PointerBuffer pQueue = stack.mallocPointer(1);
        vkGetDeviceQueue(device, queueFamilyIndex, 0, pQueue);
        graphicsQueue = new VkQueue(pQueue.get(0), device);
    }

    private void createSwapchainAndViews(MemoryStack stack) {
        VkSurfaceCapabilitiesKHR caps = VkSurfaceCapabilitiesKHR.calloc(stack);
        vkGetPhysicalDeviceSurfaceCapabilitiesKHR(physicalDevice, surface, caps);
        width = caps.currentExtent().width();
        height = caps.currentExtent().height();
        swapchainFormat = VK_FORMAT_B8G8R8A8_UNORM;
        VkSwapchainCreateInfoKHR swapInfo = VkSwapchainCreateInfoKHR.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_SWAPCHAIN_CREATE_INFO_KHR)
                .surface(surface)
                .minImageCount(Math.max(2, caps.minImageCount()))
                .imageFormat(swapchainFormat)
                .imageColorSpace(VK_COLOR_SPACE_SRGB_NONLINEAR_KHR)
                .imageExtent(caps.currentExtent())
                .imageArrayLayers(1)
                .imageUsage(VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT)
                .imageSharingMode(VK_SHARING_MODE_EXCLUSIVE)
                .preTransform(caps.currentTransform())
                .compositeAlpha(VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR)
                .presentMode(VK_PRESENT_MODE_FIFO_KHR)
                .clipped(true);
        LongBuffer pSwap = stack.mallocLong(1);
        checkVk(vkCreateSwapchainKHR(device, swapInfo, null, pSwap), "vkCreateSwapchainKHR");
        swapchain = pSwap.get(0);
        IntBuffer imgCount = stack.mallocInt(1);
        vkGetSwapchainImagesKHR(device, swapchain, imgCount, null);
        LongBuffer images = stack.mallocLong(imgCount.get(0));
        vkGetSwapchainImagesKHR(device, swapchain, imgCount, images);
        imageViews = new long[images.capacity()];
        for (int i = 0; i < imageViews.length; i++) {
            VkImageViewCreateInfo viewInfo = VkImageViewCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO)
                    .image(images.get(i))
                    .viewType(VK_IMAGE_VIEW_TYPE_2D)
                    .format(swapchainFormat);
            viewInfo.subresourceRange().aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).levelCount(1).layerCount(1);
            LongBuffer pView = stack.mallocLong(1);
            checkVk(vkCreateImageView(device, viewInfo, null, pView), "vkCreateImageView");
            imageViews[i] = pView.get(0);
        }
    }

    private void createRenderPass(MemoryStack stack) {
        VkAttachmentDescription.Buffer colorAtt = VkAttachmentDescription.calloc(1, stack)
                .format(swapchainFormat).samples(VK_SAMPLE_COUNT_1_BIT)
                .loadOp(VK_ATTACHMENT_LOAD_OP_CLEAR)
                .storeOp(VK_ATTACHMENT_STORE_OP_STORE)
                .stencilLoadOp(VK_ATTACHMENT_LOAD_OP_DONT_CARE)
                .stencilStoreOp(VK_ATTACHMENT_STORE_OP_DONT_CARE)
                .initialLayout(VK_IMAGE_LAYOUT_UNDEFINED)
                .finalLayout(VK_IMAGE_LAYOUT_PRESENT_SRC_KHR);
        VkAttachmentReference.Buffer colorRef = VkAttachmentReference.calloc(1, stack)
                .attachment(0)
                .layout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL);
        VkSubpassDescription.Buffer subpass = VkSubpassDescription.calloc(1, stack)
                .pipelineBindPoint(VK_PIPELINE_BIND_POINT_GRAPHICS)
                .colorAttachmentCount(1)
                .pColorAttachments(colorRef);
        VkRenderPassCreateInfo rpInfo = VkRenderPassCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_RENDER_PASS_CREATE_INFO)
                .pAttachments(colorAtt)
                .pSubpasses(subpass);
        LongBuffer pRp = stack.mallocLong(1);
        checkVk(vkCreateRenderPass(device, rpInfo, null, pRp), "vkCreateRenderPass");
        renderPass = pRp.get(0);
    }

    private void createFramebuffers(MemoryStack stack) {
        framebuffers = new long[imageViews.length];
        for (int i = 0; i < imageViews.length; i++) {
            VkFramebufferCreateInfo fbInfo = VkFramebufferCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_FRAMEBUFFER_CREATE_INFO)
                    .renderPass(renderPass).pAttachments(stack.longs(imageViews[i]))
                    .width(width).height(height).layers(1);
            LongBuffer pFb = stack.mallocLong(1);
            checkVk(vkCreateFramebuffer(device, fbInfo, null, pFb), "vkCreateFramebuffer");
            framebuffers[i] = pFb.get(0);
        }
    }

    private void createUboAndDescriptors(MemoryStack stack) {
        VkBufferCreateInfo bufInfo = VkBufferCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_BUFFER_CREATE_INFO)
                .size(UBO_CAPACITY_BYTES)
                .usage(VK_BUFFER_USAGE_UNIFORM_BUFFER_BIT)
                .sharingMode(VK_SHARING_MODE_EXCLUSIVE);
        LongBuffer pBuf = stack.mallocLong(1);
        checkVk(vkCreateBuffer(device, bufInfo, null, pBuf), "vkCreateBuffer(UBO)");
        uboBuffer = pBuf.get(0);
        VkMemoryRequirements memReqs = VkMemoryRequirements.calloc(stack);
        vkGetBufferMemoryRequirements(device, uboBuffer, memReqs);
        int memTypeIndex = findMemoryType(stack, memReqs.memoryTypeBits(),
                VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT);
        VkMemoryAllocateInfo allocInfo = VkMemoryAllocateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO)
                .allocationSize(memReqs.size())
                .memoryTypeIndex(memTypeIndex);
        LongBuffer pMem = stack.mallocLong(1);
        checkVk(vkAllocateMemory(device, allocInfo, null, pMem), "vkAllocateMemory(UBO)");
        uboMemory = pMem.get(0);
        vkBindBufferMemory(device, uboBuffer, uboMemory, 0);
        PointerBuffer pMapped = stack.mallocPointer(1);
        vkMapMemory(device, uboMemory, 0, UBO_CAPACITY_BYTES, 0, pMapped);
        mappedUbo = MemoryUtil.memByteBuffer(pMapped.get(0), UBO_CAPACITY_BYTES);
        uboWriter = new Std140BytesWriter(mappedUbo);
        VkDescriptorSetLayoutBinding.Buffer binding = VkDescriptorSetLayoutBinding.calloc(1, stack)
                .binding(0)
                .descriptorType(VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER)
                .descriptorCount(1)
                .stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT | VK_SHADER_STAGE_VERTEX_BIT);
        VkDescriptorSetLayoutCreateInfo dslInfo = VkDescriptorSetLayoutCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_DESCRIPTOR_SET_LAYOUT_CREATE_INFO)
                .pBindings(binding);
        LongBuffer pDsl = stack.mallocLong(1);
        checkVk(vkCreateDescriptorSetLayout(device, dslInfo, null, pDsl), "vkCreateDescriptorSetLayout");
        descriptorSetLayout = pDsl.get(0);
        VkDescriptorPoolSize.Buffer poolSize = VkDescriptorPoolSize.calloc(1, stack)
                .type(VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER)
                .descriptorCount(1);
        VkDescriptorPoolCreateInfo poolInfo = VkDescriptorPoolCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_DESCRIPTOR_POOL_CREATE_INFO)
                .pPoolSizes(poolSize).maxSets(1);
        LongBuffer pPool = stack.mallocLong(1);
        checkVk(vkCreateDescriptorPool(device, poolInfo, null, pPool), "vkCreateDescriptorPool");
        descriptorPool = pPool.get(0);
        VkDescriptorSetAllocateInfo dsAlloc = VkDescriptorSetAllocateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_DESCRIPTOR_SET_ALLOCATE_INFO)
                .descriptorPool(descriptorPool)
                .pSetLayouts(stack.longs(descriptorSetLayout));
        LongBuffer pDs = stack.mallocLong(1);
        checkVk(vkAllocateDescriptorSets(device, dsAlloc, pDs), "vkAllocateDescriptorSets");
        descriptorSet = pDs.get(0);
        VkDescriptorBufferInfo.Buffer dbi = VkDescriptorBufferInfo.calloc(1, stack)
                .buffer(uboBuffer)
                .offset(0)
                .range(UBO_CAPACITY_BYTES);
        VkWriteDescriptorSet.Buffer write = VkWriteDescriptorSet.calloc(1, stack)
                .sType(VK_STRUCTURE_TYPE_WRITE_DESCRIPTOR_SET)
                .dstSet(descriptorSet).dstBinding(0)
                .descriptorType(VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER)
                .descriptorCount(1)
                .pBufferInfo(dbi);
        vkUpdateDescriptorSets(device, write, null);
    }

    private void createCommandAndSyncObjects(MemoryStack stack) {
        VkCommandPoolCreateInfo poolInfo = VkCommandPoolCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO)
                .flags(VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT)
                .queueFamilyIndex(queueFamilyIndex);
        LongBuffer pPool = stack.mallocLong(1);
        checkVk(vkCreateCommandPool(device, poolInfo, null, pPool), "vkCreateCommandPool");
        commandPool = pPool.get(0);
        VkCommandBufferAllocateInfo allocInfo = VkCommandBufferAllocateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO)
                .commandPool(commandPool).level(VK_COMMAND_BUFFER_LEVEL_PRIMARY)
                .commandBufferCount(1);
        PointerBuffer pCmd = stack.mallocPointer(1);
        vkAllocateCommandBuffers(device, allocInfo, pCmd);
        commandBuffer = new VkCommandBuffer(pCmd.get(0), device);
        VkSemaphoreCreateInfo semInfo = VkSemaphoreCreateInfo.calloc(stack).sType(VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO);
        VkFenceCreateInfo fenceInfo = VkFenceCreateInfo.calloc(stack).sType(VK_STRUCTURE_TYPE_FENCE_CREATE_INFO).flags(VK_FENCE_CREATE_SIGNALED_BIT);
        LongBuffer pSem1 = stack.mallocLong(1), pFence = stack.mallocLong(1);
        vkCreateSemaphore(device, semInfo, null, pSem1);
        vkCreateFence(device, fenceInfo, null, pFence);
        imageAvailableSem = pSem1.get(0);
        renderFinishedSems = new long[imageViews.length];
        for (int i = 0; i < renderFinishedSems.length; i++) {
            LongBuffer pSem = stack.mallocLong(1);
            vkCreateSemaphore(device, semInfo, null, pSem);
            renderFinishedSems[i] = pSem.get(0);
        }
        inFlightFence = pFence.get(0);
    }

    private long loadShaderModule(MemoryStack stack, ShaderList shaders, ShaderType type) throws IOException, RendererException {
        Shader shader = shaders.stream()
                .filter(s -> s.type() == type)
                .findFirst()
                .orElseThrow(() -> new RendererException("Missing required shader stage: " + type));
        if (shader.format() != ShaderFormat.SPIRV) throw new RendererException("VulkanRenderer requires SPIRV shaders, but got " + shader.format() + " for " + shader.path());
        byte[] spirvBytes = loadResourceBytes(shader.path());
        if (spirvBytes.length % 4 != 0) throw new RendererException("Invalid SPIR-V bytecode length (" + spirvBytes.length + " bytes) in " + shader.path());
        ByteBuffer codeBuf = stack.malloc(spirvBytes.length).put(spirvBytes).flip();
        VkShaderModuleCreateInfo modInfo = VkShaderModuleCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_SHADER_MODULE_CREATE_INFO)
                .pCode(codeBuf);
        LongBuffer pMod = stack.mallocLong(1);
        checkVk(vkCreateShaderModule(device, modInfo, null, pMod), "vkCreateShaderModule");
        return pMod.get(0);
    }

    private byte[] loadResourceBytes(String path) throws IOException {
        String normalized = path.startsWith("/") ? path : "/" + path;
        try (InputStream in = getClass().getResourceAsStream(normalized)) {
            if (in == null) throw new IOException("Shader resource not found on classpath: " + normalized);
            return in.readAllBytes();
        }
    }

    private int findMemoryType(MemoryStack stack, int typeFilter, int properties) {
        VkPhysicalDeviceMemoryProperties memProps = VkPhysicalDeviceMemoryProperties.calloc(stack);
        vkGetPhysicalDeviceMemoryProperties(physicalDevice, memProps);
        for (int i = 0; i < memProps.memoryTypeCount(); i++) {
            if ((typeFilter & (1 << i)) != 0 && (memProps.memoryTypes(i).propertyFlags() & properties) == properties) {
                return i;
            }
        }
        throw new RuntimeException("Failed to find suitable Vulkan memory type");
    }

    private void recreateSwapchain() {
        vkDeviceWaitIdle(device);
        destroySwapchainObjects();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            createSwapchainAndViews(stack);
            createFramebuffers(stack);
        }
    }

    private void destroySwapchainObjects() {
        if (framebuffers != null) {
            for (long fb : framebuffers) vkDestroyFramebuffer(device, fb, null);
        }
        if (imageViews != null) {
            for (long view : imageViews) vkDestroyImageView(device, view, null);
        }
        if (swapchain != VK_NULL_HANDLE) {
            vkDestroySwapchainKHR(device, swapchain, null);
            swapchain = VK_NULL_HANDLE;
        }
    }

    private void destroyPipeline() {
        if (graphicsPipeline != VK_NULL_HANDLE) {
            vkDestroyPipeline(device, graphicsPipeline, null);
            graphicsPipeline = VK_NULL_HANDLE;
        }
        if (pipelineLayout != VK_NULL_HANDLE) {
            vkDestroyPipelineLayout(device, pipelineLayout, null);
            pipelineLayout = VK_NULL_HANDLE;
        }
    }

    private static void checkVk(int result, String step) {
        if (result != VK_SUCCESS) throw new RuntimeException(step + " failed with VkResult: " + result);
    }
}
