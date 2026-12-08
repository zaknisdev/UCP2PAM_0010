package com.example.ternakku.ui.navigation

// Nama route untuk Navigation Compose.
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN_LIST = "hewan_list"
    const val HEWAN_DETAIL = "hewan_detail/{id}"
    const val HEWAN_ADD = "hewan_add"
    const val HEWAN_EDIT = "hewan_edit/{id}"

    // Membuat route lengkap dengan id, misal hewan_detail/5
    fun hewanDetail(id: Int) = "hewan_detail/$id"
    fun hewanEdit(id: Int) = "hewan_edit/$id"

    // Kunci savedStateHandle untuk mengirim pesan snackbar ke layar sebelumnya.
    const val KEY_SNACKBAR = "snackbar_message"

    // Kunci savedStateHandle berisi id hewan yang baru dihapus (untuk layar daftar).
    const val KEY_DELETED_ID = "deleted_hewan_id"
}
