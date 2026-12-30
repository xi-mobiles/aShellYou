package `in`.hridayan.ashell.settings.data.remote.api

import `in`.hridayan.ashell.settings.data.remote.dto.GithubReleaseDto
import `in`.hridayan.ashell.settings.data.remote.dto.GithubRepoStatsDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject

private const val DEV_RELEASE_TAG = "dev"

class GithubApi @Inject constructor(
    private val client: HttpClient
) {
    // Fork build: updates come from the fork's own releases, never upstream's differently
    // signed APKs.
    private val baseRepoUrl = "https://api.github.com/repos/skynight137/aShellYou"

    private val releasesUrl = "$baseRepoUrl/releases"

    private val latestReleaseUrl = "$baseRepoUrl/releases/latest"

    suspend fun fetchLatestRelease(includePrerelease: Boolean): GithubReleaseDto {
        return if (includePrerelease) {
            val allReleases: List<GithubReleaseDto> = client.get(releasesUrl).body()
            // The rolling "dev" prerelease is recreated on every dev build and carries no
            // comparable version; versioned prereleases are what update checks compare.
            allReleases.first { it.tagName != DEV_RELEASE_TAG }
        } else {
            client.get(latestReleaseUrl).body()
        }
    }

    suspend fun fetchAllReleases(): List<GithubReleaseDto> {
        return client.get(releasesUrl).body()
    }

    suspend fun fetchRepoStats(): GithubRepoStatsDto {
        return client.get(baseRepoUrl).body()
    }
}
