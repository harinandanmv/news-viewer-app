package com.example.news_launcher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    private List<Article> articles = new ArrayList<>();
    private final OnArticleClickListener listener;
    private final boolean isSavedTab;

    public interface OnArticleClickListener {
        void onActionClick(Article article);
        void onItemClick(Article article);
    }

    public NewsAdapter(OnArticleClickListener listener, boolean isSavedTab) {
        this.listener = listener;
        this.isSavedTab = isSavedTab;
    }

    public void setArticles(List<Article> articles) {
        this.articles = articles;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_news, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        Article article = articles.get(position);
        holder.title.setText(article.getTitle());
        holder.source.setText(article.getSource().getName());

        Glide.with(holder.itemView.getContext())
                .load(article.getImage())
                .into(holder.image);

        if (isSavedTab) {
            holder.btnAction.setText("Remove");
        } else {
            holder.btnAction.setText("Save");
        }

        holder.btnAction.setOnClickListener(v -> listener.onActionClick(article));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(article));
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    public static class NewsViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, source;
        Button btnAction;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.newsImage);
            title = itemView.findViewById(R.id.newsTitle);
            source = itemView.findViewById(R.id.newsSource);
            btnAction = itemView.findViewById(R.id.btnSave);
        }
    }
}
