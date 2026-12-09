package com.example.perfumestockmanager.data.auth

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository(context: Context) { //класс аутентификационного репозитория

    private val auth: FirebaseAuth? = FirebaseProvider.auth(context) // наш узелок связи с FirebaseProvider
    private val firestore: FirebaseFirestore? = FirebaseProvider.firestore(context) //наш узелок связи с Cloud Firestore database

    val isConfigured: Boolean
        get() = FirebaseProvider.isConfigured // норм настроили или не

    val isSignedIn: Boolean
        get() = auth?.currentUser != null //если вошли в аккаунт?

    val currentUid: String?
        get() = auth?.currentUser?.uid // если существует айди,т.е. если аккаунт авторизован, то получим его айди?

    suspend fun signUp( //функция для регистрации
        displayName: String, //имя
        email: String, //почта
        password: String //пароль
    ): UserProfile { //должны вернуть UserProfile (отдельным файлом есть шаблон такой - тип данных как бы)
        val authInstance = requireNotNull(auth) { firebaseSetupMessage() } //если не пустой, то value = auth,
        val store = requireNotNull(firestore) { firebaseSetupMessage() } // если пустой - firebaseSetupMessage

        val result = authInstance
            .createUserWithEmailAndPassword(email.trim(), password) //убрать пробелы с помощью trim
            // готовая функция Firebase SDK, не наша.

            .awaitResult() //coroutine временно приостанавливается, пока Firebase не ответит, при этом UI-поток не блокируется.
        //result - сюда сохраним результат создания функции , но какой он? это булеан?

        val user = requireNotNull(result.user) { "Firebase did not return a user." } //если есть юзер, то соххраним, если нет - выведем "Firebase did not return a user."?
        val profile = UserProfile(
            uid = user.uid,
            displayName = displayName.trim(),
            email = user.email ?: email.trim(),
            createdAt = System.currentTimeMillis()
        )

        store.collection("users") //это наша база? или где?
            .document(user.uid)
            .set(profile)
            .awaitResult()

        return profile //вернем собранное
    }

    suspend fun signIn(email: String, password: String): UserProfile { //то же самое
        val authInstance = requireNotNull(auth) { firebaseSetupMessage() } //то же самое
        authInstance
            .signInWithEmailAndPassword(email.trim(), password) //пытаемся войти
            //signInWithEmailAndPassword вот эта функция откуда? она наша или готовая?
            .awaitResult()
        return loadRemoteProfile() //возвращаем функцию (она снизу в этом файле)
    }

    suspend fun loadRemoteProfile(): UserProfile {
        val uid = auth?.currentUser?.uid
            ?: throw IllegalStateException("No authenticated user.")
        val store = requireNotNull(firestore) { firebaseSetupMessage() } //ааа это же наша функция которая выводит сообщение!

        val snapshot = store.collection("users")
            .document(uid)
            .get()
            .awaitResult()

        return snapshot.toObject(UserProfile::class.java)
            ?: UserProfile(
                uid = uid,
                displayName = auth?.currentUser?.displayName.orEmpty(),
                email = auth?.currentUser?.email.orEmpty(),
                createdAt = 0L
            )
    }

    fun signOut() {
        auth?.signOut() //готовая функция?
    }

    private fun firebaseSetupMessage(): String =
        "Firebase is not configured. Check app/google-services.json and the Google Services Gradle plugin."
}
