package se.yverling.wearto.mobile.data.token

import androidx.datastore.core.CorruptionException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import se.yverling.wearto.mobile.data.token.datastore.TokenDataSource
import java.security.GeneralSecurityException
import javax.inject.Inject

internal class TokenRepositoryImpl @Inject constructor(
    private val tokenDataSource: TokenDataSource,
) : TokenRepository {

    override fun getToken(): Flow<String?> = tokenDataSource.tokenFlow.catch { throwable ->
        when (throwable) {
            is UnrecoverableTokenException -> throw throwable
            is CorruptionException, is GeneralSecurityException -> {
                throw UnrecoverableTokenException("Stored credential could not be decrypted or read", throwable)
            }
            else -> throw throwable
        }
    }

    override suspend fun setToken(token: String) = tokenDataSource.persistToken(token)

    override suspend fun clearToken() = tokenDataSource.clearToken()

    override fun hasToken(): Flow<Boolean> = getToken().map { it != null }
}
