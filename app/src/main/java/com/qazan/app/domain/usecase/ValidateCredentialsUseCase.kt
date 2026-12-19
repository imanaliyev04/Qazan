package com.qazan.app.domain.usecase

enum class CredentialField { EMAIL, PASSWORD, CONFIRM_PASSWORD }

/** Returns the fields that are filled in incorrectly. An empty set means the form is valid. */
class ValidateCredentialsUseCase {

    /** [confirmPassword] is null on the sign-in form, where the field does not exist. */
    operator fun invoke(
        email: String,
        password: String,
        confirmPassword: String?,
    ): Set<CredentialField> = buildSet {
        if (!EMAIL_PATTERN.matches(email.trim())) add(CredentialField.EMAIL)
        if (password.length < MIN_PASSWORD_LENGTH) add(CredentialField.PASSWORD)
        if (confirmPassword != null && confirmPassword != password) add(CredentialField.CONFIRM_PASSWORD)
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
        val EMAIL_PATTERN = Regex("""[^\s@]+@[^\s@]+\.[^\s@]{2,}""")
    }
}
