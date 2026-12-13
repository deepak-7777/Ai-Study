package com.aistudyos.app.presentation.material

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aistudyos.app.R
import com.aistudyos.app.presentation.subject.SubjectDetailFragmentArgs
import com.google.android.material.appbar.MaterialToolbar

class MaterialFragment : Fragment(R.layout.fragment_material) {

    private lateinit var adapter: MaterialAdapter
    private val args: SubjectDetailFragmentArgs by navArgs()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val btnChat =
            view.findViewById<Button>(R.id.materialList_chat)

        val btnQuiz =
            view.findViewById<Button>(R.id.materialList_quiz)

        val rv =
            view.findViewById<RecyclerView>(R.id.materialList)

        val materialTitle =
            arguments?.getString("title")

        val materialId =
            arguments?.getString("materialId")

        val toolbar =
            view.findViewById<MaterialToolbar>(
                R.id.materialList_name
            )

        toolbar.title = materialTitle ?: "Material"

        toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        adapter = MaterialAdapter(

            onClick = { _ ->

                val intent = Intent(
                    Intent.ACTION_VIEW
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_NO_HISTORY

                startActivity(intent)
            },

            onLongClick = { _, _ ->

                Toast.makeText(
                    requireContext(),
                    "Material menu coming soon",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        rv.layoutManager =
            LinearLayoutManager(requireContext())

        rv.adapter = adapter

        btnChat.setOnClickListener {

            val bundle = Bundle().apply {

                putString(
                    "subjectId",
                    args.subjectId
                )

                putString(
                    "materialId",
                    materialId
                )
            }

            findNavController().navigate(
                R.id.chatFragment,
                bundle
            )
        }

        btnQuiz.setOnClickListener {

            Toast.makeText(
                requireContext(),
                "Quiz feature coming",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}