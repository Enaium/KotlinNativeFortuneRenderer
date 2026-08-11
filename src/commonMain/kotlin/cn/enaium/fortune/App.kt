package cn.enaium.fortune

import cn.enaium.fortune.core.Renderer
import cn.enaium.sdl.*
import kotlinx.coroutines.*
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class, DelicateCoroutinesApi::class)
fun run(
    width: Int = 800,
    height: Int = 600,
    samplePerPixel: Int = 10,
    minDepth: Int = 3,
    maxDepth: Int = 10,
    configFilename: String = "scenes/demo.json",
) {
    SDL.setMainReady()

    var headless = false
    if (!SDL.init(SDLInitFlags.VIDEO or SDLInitFlags.EVENTS)) {
        println("video init failed (${SDL.error()}); falling back to the dummy driver")
        check(SDL.setHint("SDL_VIDEO_DRIVER", "dummy")) { "SDL_SetHint failed: ${SDL.error()}" }
        check(SDL.init(SDLInitFlags.VIDEO or SDLInitFlags.EVENTS)) {
            "SDL_Init failed: ${SDL.error()}"
        }
        headless = true
    }

    println("SDL ${SDL.version()} (${SDL.revision()})")
    println("Video driver: ${SDL.getCurrentVideoDriver()}")
    headless = headless || SDL.getCurrentVideoDriver() == "dummy"

    val renderer = Renderer(width, height, samplePerPixel, minDepth, maxDepth, configFilename)
    val totalPixels = width * height
    val workerCount = maxOf(1, 8)
    println("mode: ${if (headless) "headless" else "windowed"}, workers: $workerCount")

    val counter = AtomicInt(0)
    val renderDispatcher = newFixedThreadPoolContext(workerCount, "render")
    val renderScope = CoroutineScope(renderDispatcher)
    renderScope.launch {
        renderWorkers(renderer, totalPixels, counter, workerCount, renderDispatcher)
    }

    SDL.createWindow(
        title = "Fortune Renderer",
        width = width,
        height = height,
    ).use { window ->
        SDL.createRenderer(window).use { sdlRenderer ->
            val texture = sdlRenderer.createTexture(
                format = SDLPixelFormat.ARGB32,
                access = SDLTextureAccess.STREAMING,
                width = width,
                height = height,
            )

            var running = true
            var frames = 0
            val start = SDL.getTicks()

            while (running) {
                while (true) {
                    val event = SDL.pollEvent() ?: break
                    when (event) {
                        is SDLEvent.Quit -> running = false
                        is SDLEvent.Window ->
                            if (event.type == SDLWindowEventType.CLOSE_REQUESTED) {
                                running = false
                            }

                        is SDLEvent.Key ->
                            if (event.down && event.keycode == SDLKeycode.ESCAPE) {
                                running = false
                            }

                        else -> Unit
                    }
                }

                texture.update(null, renderer.pixels, width * 4)

                sdlRenderer.drawColor = SDLColor(0, 0, 0, 255)
                sdlRenderer.clear()
                sdlRenderer.renderTexture(
                    texture = texture,
                    dst = SDLFRect(0f, 0f, width.toFloat(), height.toFloat()),
                )
                sdlRenderer.present()

                frames++
                val counted = counter.load()

                if (counted >= totalPixels) {
                    if (headless) {
                        running = false
                    } else {
                        SDL.delay(100)
                    }
                } else if (!headless) {
                    SDL.delay(16)
                }
            }

            println("ran $frames frames")
            texture.close()
        }
    }

    renderScope.cancel()
    SDL.quit()
    println("done")
}

@OptIn(ExperimentalAtomicApi::class)
private suspend fun renderWorkers(
    renderer: Renderer,
    totalPixels: Int,
    counter: AtomicInt,
    workers: Int,
    dispatcher: CoroutineDispatcher,
) {
    coroutineScope {
        repeat(workers) {
            launch(dispatcher) {
                while (true) {
                    val i = counter.addAndFetch(1) - 1
                    if (i >= totalPixels) break
                    renderer.renderPixel(i)
                }
            }
        }
    }
}
