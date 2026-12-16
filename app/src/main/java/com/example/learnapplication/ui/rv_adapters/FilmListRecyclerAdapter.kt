package com.example.learnapplication.ui.rv_adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.learnapplication.domain.Film
import com.example.learnapplication.R

//import kotlinx.android.synthetic.main.film_item.view.*

//в параметр передаем слушатель, чтобы мы потом могли обрабатывать нажатия из класса активити
class FilmListRecyclerAdapter(private val clickListener: OnItemClickListener) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    //Здесь у нас хранится список элементов для RV
    private var items = mutableListOf<Film>()

    //Этот метод нужно переопределить на возврат количества элементов в списке RV
    override fun getItemCount() = items.size

    //В этом методе мы привязываем наш view holder и передаем туда "надутую" верстку нашего фильма
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        //вариант с отрисовкой в FilmViewHolder
                val view = LayoutInflater.from(parent.context).inflate(R.layout.film_item, parent, false)
                // Передаем clickListener прямо в ViewHolder при его создании
                return FilmViewHolder(view, clickListener)
        //        return FilmViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.film_item, parent, false))
    }

    //В этом методе будет привязка полей из объекта Film, к view из film_item.xml
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        //Проверяем какой у нас ViewHolder
        if (holder is FilmViewHolder) {
            val currentFilm = items[position] // Запоминаем объект
            holder.bind(currentFilm)

            holder.itemView.setOnClickListener {
                // Передаем объект, который был привязан к этому ViewHolder
                clickListener.click(currentFilm)
            }
//            Вариант с использованием bindingAdapterPosition,
//            требует в build.gradle.kts implementation("androidx.recyclerview:recyclerview:1.3.2") или более ранние для compileSdk = 34
//
//            val film = items[position] // Берем текущий объект
//            holder.bind(film)
//
//            holder.itemView.setOnClickListener {
//                // Используем bindingAdapterPosition вместо position
//                val currentPosition = holder.bindingAdapterPosition
//
//                // Проверяем, не находится ли элемент в процессе удаления (NO_POSITION)
//                if (currentPosition != RecyclerView.NO_POSITION) {
//                    clickListener.click(items[currentPosition])
//                }
//            }
        }
    }


    fun updateList(newList: List<Film>) {
        // 1. Создаем "старый" список как копию текущего состояния,
        // чтобы изменения в items не повлияли на процесс сравнения.
        val oldList = items.toMutableList()

        // 2. Создаем новый список (тоже копию, чтобы избежать проблем с ссылками)
        val listToUpdate = newList.toMutableList()

        // 3. Инициализируем наш DiffCallback
        val diffCallback = FilmListDiff(oldList, listToUpdate)

        // 4. Вычисляем разницу между старым и новым списком
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        // 5. Сообщаем адаптеру, какие именно элементы изменились, добавились или удалились.
        // 'this' — это текущий экземпляр адаптера.
        diffResult.dispatchUpdatesTo(this)

        // 6. Обновляем наш основной источник данных
        items.clear()
        items.addAll(listToUpdate)
    }

    //Интерфейс для обработки кликов
    interface OnItemClickListener {
        fun click(film: Film)
        // Создаем метод для кнопки избранное
        fun onFavoriteClick(film: Film, position: Int)
        //Создаем метод для кнопки смотреть позже
        fun onWatchLaterClick(film: Film, position: Int)
    }
}