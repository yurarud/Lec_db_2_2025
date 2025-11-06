package com.example.lec_db_1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.lec_db_1.databinding.FragmentEditTaskBinding

class EditTaskFragment : Fragment() {

    private var _binding: FragmentEditTaskBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: TasksViewModel
    private var taskId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        taskId = requireArguments().getLong(ARG_TASK_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditTaskBinding.inflate(inflater, container, false)
        val view = binding.root

        val application = requireNotNull(this.activity).application
        val dao = TaskDatabase.getInstance(application).taskDao
        val factory = TasksViewModelFactory(dao)

        // Той самий ViewModel, що й у TasksFragment
        viewModel = ViewModelProvider(
            requireActivity(), factory
        ).get(TasksViewModel::class.java)

        // Підписуємось на конкретну задачу
        viewModel.getTask(taskId).observe(viewLifecycleOwner) { task ->
            if (task != null) {
                binding.editTaskName.setText(task.taskName)
                binding.editTaskDone.isChecked = task.taskDone
            }
        }

        binding.saveEditedButton.setOnClickListener {
            val newName = binding.editTaskName.text.toString()
            val done = binding.editTaskDone.isChecked

            viewModel.updateTask(taskId, newName, done)

            // Повертаємось до списку
            parentFragmentManager.popBackStack()
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_TASK_ID = "task_id"

        fun newInstance(taskId: Long): EditTaskFragment {
            val fragment = EditTaskFragment()
            fragment.arguments = Bundle().apply {
                putLong(ARG_TASK_ID, taskId)
            }
            return fragment
        }
    }
}
