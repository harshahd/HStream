package com.harshaapps.hstream.channels;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.harshaapps.hstream.R;
import java.util.ArrayList;
import java.util.List;
import android.util.Log;

public class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.ChannelViewHolder> {
    private static final String TAG = "ChannelAdapter";
    private List<Channel> channels = new ArrayList<>();
    private OnChannelClickListener onChannelClickListener;

    public interface OnChannelClickListener {
        void onChannelClick(Channel channel);
    }

    public void setOnChannelClickListener(OnChannelClickListener listener) {
        this.onChannelClickListener = listener;
    }

    public void setChannels(List<Channel> channels) {
        Log.d(TAG, "setChannels called with: " + (channels != null ? channels.size() : "null") + " channels");
        this.channels = channels != null ? channels : new ArrayList<>();
        Log.d(TAG, "Notifying data set changed");
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChannelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d(TAG, "Creating new ViewHolder");
        try {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_channel, parent, false);
            return new ChannelViewHolder(view);
        } catch (Exception e) {
            Log.e(TAG, "Error creating ViewHolder: " + e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull ChannelViewHolder holder, int position) {
        if (position < channels.size()) {
            Channel channel = channels.get(position);
            Log.d(TAG, "Binding channel at position " + position + ": " + channel.getChannelName());
            holder.bind(channel);
        } else {
            Log.e(TAG, "Position out of bounds: " + position + ", total: " + channels.size());
        }
    }

    @Override
    public int getItemCount() {
        int count = channels.size();
        Log.d(TAG, "getItemCount: " + count);
        return count;
    }

    class ChannelViewHolder extends RecyclerView.ViewHolder {
        private final TextView channelName;
        private final TextView channelLanguage;
        private final TextView channelCategory;
        private final ImageView channelLogo;
        private static final String TAG = "ChannelViewHolder";

        public ChannelViewHolder(@NonNull View itemView) {
            super(itemView);
            Log.d(TAG, "ViewHolder constructor called");

            channelName = itemView.findViewById(R.id.tv_channel_name);
            channelLanguage = itemView.findViewById(R.id.tv_channel_language);
            channelCategory = itemView.findViewById(R.id.tv_channel_category);
            channelLogo = itemView.findViewById(R.id.iv_channel_logo);

            if (channelName == null) Log.e(TAG, "channelName view is null");
            if (channelLanguage == null) Log.e(TAG, "channelLanguage view is null");
            if (channelCategory == null) Log.e(TAG, "channelCategory view is null");
            if (channelLogo == null) Log.e(TAG, "channelLogo view is null");

            // Set click listener on the entire item view
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && onChannelClickListener != null) {
                    Channel channel = channels.get(position);
                    Log.d(TAG, "Channel clicked: " + channel.getChannelName());
                    onChannelClickListener.onChannelClick(channel);
                }
            });

            Log.d(TAG, "ViewHolder initialized successfully");
        }

        public void bind(Channel channel) {
            Log.d(TAG, "Binding channel: " + channel.getChannelName());

            if (channelName != null) {
                channelName.setText(channel.getChannelName());
                Log.d(TAG, "Set channel name: " + channel.getChannelName());
            } else {
                Log.e(TAG, "channelName is null, cannot set text");
            }

            if (channelLanguage != null) {
                String language = channel.getChannelLanguage();
                channelLanguage.setText(language);
                Log.d(TAG, "Set channel language: " + language);
            } else {
                Log.e(TAG, "channelLanguage is null, cannot set text");
            }

            if (channelCategory != null) {
                String category = channel.getChannelCategory();
                channelCategory.setText(category);
                Log.d(TAG, "Set channel category: " + category);
            } else {
                Log.e(TAG, "channelCategory is null, cannot set text");
            }

            if (channelLogo != null) {
                channelLogo.setImageResource(R.drawable.ic_tv);
                Log.d(TAG, "Set channel logo placeholder");
            } else {
                Log.e(TAG, "channelLogo is null, cannot set image");
            }
        }
    }
}