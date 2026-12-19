package com.qazan.app.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

class ValidateCredentialsUseCaseTest {

    private val validate = ValidateCredentialsUseCase()

    @Test
    fun `correct sign in form has no errors`() {
        assertEquals(emptySet<CredentialField>(), validate("aru@mail.com", "secret1", null))
    }

    @Test
    fun `every wrong field is reported`() {
        assertEquals(CredentialField.entries.toSet(), validate("aru@mail", "123", "321"))
    }
}
