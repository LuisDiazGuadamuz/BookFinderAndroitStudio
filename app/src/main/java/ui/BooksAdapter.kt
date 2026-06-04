package ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.bookfinder.R
import data.model.BookItem

class BooksAdapter(private var books: List<BookItem> = emptyList()) :
    RecyclerView.Adapter<BooksAdapter.BookViewHolder>() {

    fun updateBooks(newBooks: List<BookItem>) {
        books = newBooks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount(): Int = books.size

    class BookViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val ivThumbnail: ImageView = view.findViewById(R.id.ivThumbnail)
        private val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        private val tvAuthors: TextView = view.findViewById(R.id.tvAuthors)
        private val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        private val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        private val vCategoryIndicator: View = view.findViewById(R.id.vCategoryIndicator)

        fun bind(book: BookItem) {
            val info = book.volumeInfo
            tvTitle.text = info.title ?: "Sin título"
            tvAuthors.text = info.authors?.joinToString(", ") ?: "Autor desconocido"
            tvDescription.text = info.description ?: "Sin descripción"
            
            val category = info.categories?.firstOrNull() ?: "General"
            tvCategory.text = category
            
            val color = getCategoryColor(category)
            vCategoryIndicator.setBackgroundColor(color)
            tvCategory.setTextColor(color)

            val url = info.imageLinks?.thumbnail?.replace("http://", "https://")
            
            Glide.with(itemView.context)
                .load(url)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(ivThumbnail)
        }

        private fun getCategoryColor(category: String): Int {
            return when (category.lowercase()) {
                "computers", "technology", "programming" -> Color.parseColor("#2196F3") // Azul
                "fiction", "juvenile fiction" -> Color.parseColor("#E91E63") // Rosa
                "science" -> Color.parseColor("#4CAF50") // Verde
                "history" -> Color.parseColor("#FF9800") // Naranja
                "business", "economics" -> Color.parseColor("#795548") // Marrón
                else -> Color.parseColor("#607D8B") // Gris azulado
            }
        }
    }
}