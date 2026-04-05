package com.example.news_launcher;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;

public class ArticleDetailFragment extends Fragment {

    private static final String ARG_ARTICLE = "article";
    private Article article;

    public static ArticleDetailFragment newInstance(Article article) {
        ArticleDetailFragment fragment = new ArticleDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ARTICLE, article);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            article = (Article) getArguments().getSerializable(ARG_ARTICLE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_article_detail, container, false);

        ImageView image = view.findViewById(R.id.detailImage);
        TextView title = view.findViewById(R.id.detailTitle);
        TextView source = view.findViewById(R.id.detailSource);
        TextView description = view.findViewById(R.id.detailDescription);
        TextView content = view.findViewById(R.id.detailContent);
        Button btnSource = view.findViewById(R.id.btnSource);

        if (article != null) {
            title.setText(article.getTitle());
            source.setText(article.getSource().getName());
            description.setText(article.getDescription());
            content.setText(article.getContent());

            Glide.with(this).load(article.getImage()).into(image);

            btnSource.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(article.getUrl()));
                startActivity(intent);
            });
        }

        return view;
    }
}
