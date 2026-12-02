package com.kgameguy.statusscreen.data.remote

enum class LoginProblem { BAD_CREDENTIALS, TOO_MANY_ATTEMPTS, UNEXPECTED_STATUS }

class LoginException(val problem: LoginProblem, val status: Int = 0) :
    Exception("Sign-in failed: $problem ($status)")
class AuthException : Exception("The server no longer accepts this login.")
class ApiException(val status: Int) : Exception("The server answered $status.")
class CursorResetException : Exception("The server's history no longer matches this device.")
