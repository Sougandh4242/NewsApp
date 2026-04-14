package com.example.modernnewsapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.modernnewsapp.R;
import com.example.modernnewsapp.models.VideoArticle; // Using our new Video model

import java.util.List;


public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private final Context context;
    private final List<VideoArticle> videos;
    private boolean isHeadlinesOnly = false;

    public VideoAdapter(Context context, List<VideoArticle> videos) {
        this.context = context;
        this.videos = videos;
    }

    public void setHeadlinesOnly(boolean headlinesOnly) {
        isHeadlinesOnly = headlinesOnly;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the new item_video_result.xml layout
        View view = LayoutInflater.from(context).inflate(R.layout.item_video_result, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoArticle video = videos.get(position);

        // Set the title and the new channel title
        holder.titleTextView.setText(video.getTitle());
        holder.sourceTextView.setText(video.getChannelTitle());

        // Load the thumbnail
        Glide.with(context)
                .load(video.getUrlToImage())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_foreground)
                .into(holder.imageView);

        // Handle the "Headlines Only" switch
        if (isHeadlinesOnly) {
            holder.imageView.setVisibility(View.GONE);
            holder.cardView.setCardElevation(0f);
            holder.cardView.setRadius(0f);
        } else {
            holder.imageView.setVisibility(View.VISIBLE);
            holder.cardView.setCardElevation(2 * context.getResources().getDisplayMetrics().density); // 2dp
            holder.cardView.setRadius(8 * context.getResources().getDisplayMetrics().density); // 8dp
        }

        // --- This is the YouTube click listener ---
        holder.itemView.setOnClickListener(v -> {
            String videoId = video.getVideoId();

            if (videoId != null && !videoId.isEmpty()) {
                // Try to open in the YouTube app first
                Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + videoId));
                // Fallback to web browser
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + videoId));

                try {
                    context.startActivity(appIntent);
                } catch (Exception e) {
                    context.startActivity(webIntent);
                }
            } else {
                Toast.makeText(context, "Could not load video", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    // This is the ViewHolder for our new item_video_result.xml layout
    public static class VideoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleTextView;
        TextView sourceTextView; // The new TextView for the channel name
        CardView cardView;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find all the views from the new layout
            imageView = itemView.findViewById(R.id.ivVideoImage);
            titleTextView = itemView.findViewById(R.id.tvVideoTitle);
            sourceTextView = itemView.findViewById(R.id.tvVideoSource);
            cardView = itemView.findViewById(R.id.cardViewVideo);
        }
    }
}