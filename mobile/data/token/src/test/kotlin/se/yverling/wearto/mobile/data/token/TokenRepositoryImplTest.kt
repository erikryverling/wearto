package se.yverling.wearto.mobile.data.token

import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.longs.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import se.yverling.wearto.mobile.data.token.datastore.TokenDataSource
import se.yverling.wearto.mobile.data.token.datastore.TokenDataSourceImpl
import java.io.File
import java.io.IOException

private class TokenRepositoryImplTest {

    @TempDir
    lateinit var tempDir: File

    private lateinit var tokenFile: File
    private lateinit var testAead: Aead
    private var activeScope: CoroutineScope? = null

    @BeforeEach
    fun setUp() {
        AeadConfig.register()
        testAead = KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
        tokenFile = File(tempDir, TokenDataSourceImpl.DATASTORE_FILE_NAME)
    }

    @AfterEach
    fun tearDown() {
        activeScope?.cancel()
    }

    private fun createRepository(
        file: File = tokenFile,
        aead: Aead = testAead,
    ): TokenRepositoryImpl {
        activeScope?.cancel()
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        activeScope = scope
        val dataStore = TokenDataSourceImpl.createDataStore(
            aead = aead,
            scope = scope,
            produceFile = { file },
        )
        val tokenDataSource = TokenDataSourceImpl(dataStore)
        return TokenRepositoryImpl(tokenDataSource = tokenDataSource)
    }

    @Test
    fun `setToken should store credential using AEAD encrypted storage and emit it via getToken`() = runTest {
        val repository = createRepository()
        val token = "todoist_secret_token_123"

        repository.setToken(token)

        repository.getToken().first() shouldBe token
        repository.hasToken().first().shouldBeTrue()
        tokenFile.exists().shouldBeTrue()
        tokenFile.length() shouldBeGreaterThan 0L
    }

    @Test
    fun `launching repository with existing AEAD credential should load token across restart`() = runTest {
        val initialRepository = createRepository()
        val token = "persisted_token_456"
        initialRepository.setToken(token)

        val restartedRepository = createRepository()

        restartedRepository.getToken().first() shouldBe token
        restartedRepository.hasToken().first().shouldBeTrue()
    }

    @Test
    fun `clearToken should explicitly persist absent state to AEAD store so token remains absent across restart`() = runTest {
        val repository = createRepository()
        repository.setToken("token_to_clear")

        repository.clearToken()

        repository.getToken().first().shouldBeNull()
        repository.hasToken().first().shouldBeFalse()

        val restartedRepository = createRepository()
        restartedRepository.getToken().first().shouldBeNull()
        restartedRepository.hasToken().first().shouldBeFalse()
    }

    @Test
    fun `clearToken should write non-empty ciphertext to disk rather than an empty file`() = runTest {
        val repository = createRepository()
        repository.setToken("some_token")
        repository.clearToken()

        tokenFile.exists().shouldBeTrue()
        tokenFile.length() shouldBeGreaterThan 0L
    }

    @Test
    fun `clean install should emit null and hasToken false without creating empty credential artifacts`() = runTest {
        val repository = createRepository()

        repository.getToken().first().shouldBeNull()
        repository.hasToken().first().shouldBeFalse()
        tokenFile.exists().shouldBeFalse()
    }

    @Test
    fun `corrupted AEAD data should throw UnrecoverableTokenException and preserve stored data`() = runTest {
        tokenFile.writeBytes(byteArrayOf(0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08))

        val repository = createRepository()

        shouldThrow<UnrecoverableTokenException> {
            repository.getToken().first()
        }

        tokenFile.exists().shouldBeTrue()
        tokenFile.length() shouldBeGreaterThan 0L
    }

    @Test
    fun `AEAD data with wrong key should throw UnrecoverableTokenException and preserve stored data`() = runTest {
        val repository = createRepository()
        repository.setToken("valid_token")

        val wrongAead = KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)

        val wrongKeyRepository = createRepository(aead = wrongAead)

        shouldThrow<UnrecoverableTokenException> {
            wrongKeyRepository.getToken().first()
        }

        tokenFile.exists().shouldBeTrue()
        tokenFile.length() shouldBeGreaterThan 0L
    }

    @Test
    fun `transient IOException should propagate without wrapping in UnrecoverableTokenException`() = runTest {
        val repository = TokenRepositoryImpl(
            tokenDataSource = object : TokenDataSource {
                override val tokenFlow: Flow<String?> = flow {
                    throw IOException("Temporary I/O error")
                }

                override suspend fun persistToken(token: String) = Unit

                override suspend fun clearToken() = Unit
            }
        )

        shouldThrow<IOException> {
            repository.getToken().first()
        }
    }
}
