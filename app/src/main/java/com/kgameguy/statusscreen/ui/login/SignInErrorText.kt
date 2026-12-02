package com.kgameguy.statusscreen.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.data.repository.SignInResult

@Composable
fun SignInResult.Failure.text(): String {
    return when (this) {
        SignInResult.InvalidServer -> stringResource(R.string.error_invalid_server)
        SignInResult.MissingCredentials -> stringResource(R.string.error_credentials_required)
        SignInResult.BadCredentials -> stringResource(R.string.login_error_credentials)
        SignInResult.TooManyAttempts -> stringResource(R.string.login_error_too_many)
        is SignInResult.UnexpectedStatus -> stringResource(R.string.login_error_status, status)
        is SignInResult.Unreachable -> stringResource(R.string.error_cannot_reach, address, detail)
        is SignInResult.Other -> stringResource(R.string.login_error_failed, detail)
    }
}
