package dam_a52057.wastewatch.ui.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// A mensagem de login e igual para email e palavra-passe errados,
// para nao revelar que emails tem conta
fun mensagemDeErro(erro: Throwable?): String = when (erro) {
    is FirebaseAuthWeakPasswordException -> "A palavra-passe deve ter pelo menos 6 caracteres"
    is FirebaseAuthInvalidCredentialsException,
    is FirebaseAuthInvalidUserException -> "Email ou palavra-passe incorretos"
    is FirebaseAuthUserCollisionException -> "Não foi possível criar a conta com este email"
    is FirebaseNetworkException -> "Sem ligação à internet"
    is FirebaseTooManyRequestsException -> "Demasiadas tentativas. Tenta mais tarde"
    else -> "Ocorreu um erro. Tenta novamente"
}
