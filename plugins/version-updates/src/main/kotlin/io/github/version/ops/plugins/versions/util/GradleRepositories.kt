package io.github.version.ops.plugins.versions.util

import io.github.oshai.kotlinlogging.KotlinLogging
import org.gradle.api.Project
import org.gradle.api.artifacts.repositories.MavenArtifactRepository

private val logger = KotlinLogging.logger {}

object GradleRepositories {

    fun findMavenRepositories(project: Project) =
        findRepositories(project, MavenArtifactRepository::class.java)
            .map { it.url.toString() }

    fun <T> findRepositories(
        project: Project,
        clazz: Class<T>,
        list: ArrayList<T> = ArrayList(1000)
    ): List<T> {
        logger.debug { "Project ${project.name}" }

        project.repositories.forEach { repository ->
            if (clazz.isInstance(repository)) {
                @Suppress("UNCHECKED_CAST")
                list.add(repository as T)
                logger.debug { "add repository ${repository.name}" }
            }
        }
        project.subprojects { subproject ->
            findRepositories(subproject, clazz, list)
        }
        return list
    }

}