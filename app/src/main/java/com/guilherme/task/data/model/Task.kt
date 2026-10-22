package com.guilherme.task.data.model

import android.os.Parcelable
import com.guilherme.task.util.FirebaseHelper
import kotlinx.parcelize.Parcelize

@Parcelize
data class Task(
    var id: String = "",
    var description: String = "",
    // por padrão, toda nova tarefa é criada com o status TODO.
    var status: Status = Status.TODO
) : Parcelable {
    init {
        this.id = FirebaseHelper.getDatabase().push().key ?: ""
    }
}
