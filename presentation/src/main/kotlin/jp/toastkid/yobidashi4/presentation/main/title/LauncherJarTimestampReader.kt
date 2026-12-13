package jp.toastkid.yobidashi4.presentation.main.title

class LauncherJarTimestampReader {

    private val timestamp: String? by lazy {
        javaClass.classLoader
            .getResourceAsStream("build-info.properties")
            ?.use { stream ->
                val props = java.util.Properties()
                props.load(stream)
                props.getProperty("build.timestamp")
            }
    }

    operator fun invoke(resource: String = System.getProperty("java.class.path")): String? {
        return timestamp
    }

}