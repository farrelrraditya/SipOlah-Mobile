package com.example.sipolahmobile.ui.feature.antrian

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import com.example.sipolahmobile.R
import com.example.sipolahmobile.data.local.entity.ResidentEntity
import com.example.sipolahmobile.util.WhatsappValidator

class ResidentSuggestionAdapter(
    context: Context,
    private var items: List<ResidentEntity> = emptyList()
) : ArrayAdapter<ResidentEntity>(context, R.layout.item_resident_suggestion, items) {

    fun updateItems(newItems: List<ResidentEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): ResidentEntity? = items.getOrNull(position)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(
            R.layout.item_resident_suggestion,
            parent,
            false
        )
        val item = getItem(position)
        if (item != null) {
            val tvName = view.findViewById<TextView>(R.id.tvSuggestionName)
            val tvPhone = view.findViewById<TextView>(R.id.tvSuggestionPhone)
            tvName.text = item.name
            tvPhone.text = WhatsappValidator.formatDisplay(item.whatsapp)
        }
        return view
    }

    // Hindari penyaringan bawaan adapter karena query disaring oleh database
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                return FilterResults().apply {
                    values = items
                    count = items.size
                }
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                notifyDataSetChanged()
            }

            override fun convertResultToString(resultValue: Any?): CharSequence {
                return (resultValue as? ResidentEntity)?.name ?: ""
            }
        }
    }
}
