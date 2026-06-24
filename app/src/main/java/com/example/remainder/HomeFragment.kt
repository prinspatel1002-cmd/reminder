package com.example.remainder

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchBar: EditText
    private lateinit var dbHelper: DBHelper
    private var list = ArrayList<ReminderModel>()
    private lateinit var adapter: ReminderAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_home, container, false)

        recyclerView = view.findViewById(R.id.recyclerView)
        searchBar = view.findViewById(R.id.searchBar)

        dbHelper = DBHelper(requireContext())

        adapter = ReminderAdapter(requireContext(), list)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadData()

        // 🔍 SEARCH (FIXED)
        searchBar.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {

                val filteredList = ArrayList<ReminderModel>()

                if (s.isEmpty()) {
                    loadData()
                    return
                }

                for (item in dbHelper.getAllReminders()) {
                    if (item.title.lowercase(Locale.getDefault())
                            .contains(s.toString().lowercase(Locale.getDefault()))
                    ) {
                        filteredList.add(item)
                    }
                }

                // 🔥 SAME adapter update karo (new adapter mat banao)
                list.clear()
                list.addAll(filteredList)
                adapter.notifyDataSetChanged()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // 👉 SWIPE DELETE (FIXED)
        val simpleCallback = object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

                val position = viewHolder.adapterPosition
                val model = list[position]

                dbHelper.deleteReminder(model.id)

                list.removeAt(position)
                adapter.notifyItemRemoved(position)

                Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
            }
        }

        ItemTouchHelper(simpleCallback).attachToRecyclerView(recyclerView)

        return view
    }

    // 🔄 Load Data
    private fun loadData() {
        list.clear()
        list.addAll(dbHelper.getAllReminders())
        adapter.notifyDataSetChanged()
    }

    // 🔄 Auto refresh (VERY IMPORTANT)
    override fun onResume() {
        super.onResume()
        loadData()
    }
}