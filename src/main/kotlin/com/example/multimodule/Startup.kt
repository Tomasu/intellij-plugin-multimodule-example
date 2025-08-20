package com.example.multimodule

import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.startup.StartupActivity

class Startup : ProjectActivity {
    override suspend fun execute(project: Project) {
        thisLogger().info("Plugin startup!")
    }
}