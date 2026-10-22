package com.guilherme.task.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.guilherme.task.R
import com.guilherme.task.data.model.Status
import com.guilherme.task.data.model.Task
import com.guilherme.task.databinding.FragmentFormTaskBinding
import com.guilherme.task.util.FirebaseHelper
import com.guilherme.task.util.initToolbar
import com.guilherme.task.util.showBottomSheet

class FormTaskFragment : BaseFragment() {

    private var _binding: FragmentFormTaskBinding? = null
    private val binding get() = _binding!!

    // Alocação de memória para variável e instanciar mais tarde
    private lateinit var task: Task
    private var newTask: Boolean = true
    private var status: Status = Status.TODO

    private val viewModel: TaskViewModel by activityViewModels()
    private val args: FormTaskFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initToolbar(binding.toolbar)
        getArgs()
        initListener()
    }

    private fun getArgs() {
        args.task.let {
            if (it != null) {
                this.task = it
                configTask()
            }
        }
    }

    private fun configTask() {
        newTask = false
        status = task.status
        binding.textToolbar.setText(R.string.text_toolbar_update_form_task_fragment)

        binding.editTextDescricao.setText(task.description)
        setStatus()
    }

    private fun setStatus() {
        val id = when (task.status) {
            Status.TODO -> R.id.rbTodo
            Status.DOING -> R.id.rbDoing
            else -> R.id.rbDone
        }

        binding.radioGroup.check(id)
    }

    private fun initListener() {
        binding.buttonSave.setOnClickListener {
            validateData()
        }

        // Evento que monitora a mudança de escolha do radioGroup
        binding.radioGroup.setOnCheckedChangeListener { _, id ->
            status = when (id) {
                R.id.rbTodo -> Status.TODO
                R.id.rbDoing -> Status.DOING
                else -> Status.DONE
            }
        }
    }

    private fun validateData() {
        val description = binding.editTextDescricao.text.toString().trim()

        if (description.isNotBlank()) {
            hideKeyboard()

            if (newTask) task = Task()

            task.description = description
            task.status = status

            saveTask()
        } else {
            showBottomSheet(message = getString(R.string.description_empty_form_task_fragment))
        }
    }

    private fun saveTask() {
        // Valida autenticação
        val userId = FirebaseHelper.getIdUSer()
        if (userId.isBlank()) {
            showBottomSheet(message = "Ocorreu um erro! Por favor tente novamente mais tarde.")
            return
        }

        // Mostra loading
        binding.progressBar.isVisible = true

        FirebaseHelper.getDatabase()
            .child("task")
            .child(userId)
            .child(task.id)
            .setValue(task)
            .addOnCompleteListener { result ->
                // Oculta loading em qualquer caso
                binding.progressBar.isVisible = false

                if (result.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        R.string.text_save_sucess_form_task_fragment,
                        Toast.LENGTH_SHORT
                    ).show()

                    if (newTask) {
                        // Criando nova tarefa
                        findNavController().popBackStack()
                    } else {
                        // Editando tarefa
                        Toast.makeText(
                            requireContext(),
                            R.string.text_update_sucess_form_task_fragment,
                            Toast.LENGTH_SHORT
                        ).show()

                        viewModel.setUpdateTask(task)

                        binding.progressBar.isVisible = false
                    }
                } else {
                    binding.progressBar.isVisible = false
                    val errorMessage = result.exception?.message ?: getString(R.string.error_generic)
                    showBottomSheet(message = errorMessage)
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
