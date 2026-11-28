package com.example.plantcare.util

import android.content.Context
import com.example.plantcare.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

fun authErrorMessage(context: Context, e: Exception?): String {
    val resId = when (e) {
        is FirebaseAuthWeakPasswordException -> R.string.err_weak_password
        is FirebaseAuthInvalidUserException -> R.string.err_user_not_found
        is FirebaseAuthInvalidCredentialsException -> R.string.err_invalid_credentials
        is FirebaseAuthUserCollisionException -> R.string.err_email_exists
        is FirebaseNetworkException -> R.string.err_network
        else -> R.string.err_generic
    }
    return context.getString(resId)
}

fun firestoreErrorMessage(context: Context, e: Exception): String {
    val code = (e as? FirebaseFirestoreException)?.code
    val resId = when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> R.string.err_permission
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> R.string.err_network
        else -> R.string.err_generic
    }
    return context.getString(resId)
}
