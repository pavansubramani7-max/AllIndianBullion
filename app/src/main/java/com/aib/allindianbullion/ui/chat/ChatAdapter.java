package com.aib.allindianbullion.ui.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.aib.allindianbullion.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_USER    = 0;
    private static final int VIEW_BOT     = 1;
    private static final int VIEW_TYPING  = 2;

    private final List<ChatMessage> messages = new ArrayList<>();
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a", Locale.US);

    public void addMessage(ChatMessage msg) {
        messages.add(msg);
        notifyItemInserted(messages.size() - 1);
    }

    public void removeTyping() {
        for (int i = messages.size() - 1; i >= 0; i--) {
            if (messages.get(i).type == ChatMessage.Type.TYPING) {
                messages.remove(i);
                notifyItemRemoved(i);
                return;
            }
        }
    }

    public void clear() {
        messages.clear();
        notifyDataSetChanged();
    }

    @Override public int getItemViewType(int position) {
        switch (messages.get(position).type) {
            case USER:   return VIEW_USER;
            case TYPING: return VIEW_TYPING;
            default:     return VIEW_BOT;
        }
    }

    @NonNull @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_USER)
            return new UserVH(inf.inflate(R.layout.item_chat_user, parent, false));
        if (viewType == VIEW_TYPING)
            return new TypingVH(inf.inflate(R.layout.item_chat_typing, parent, false));
        return new BotVH(inf.inflate(R.layout.item_chat_bot, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        if (holder instanceof UserVH) {
            ((UserVH) holder).tvText.setText(msg.text);
            ((UserVH) holder).tvTime.setText(timeFmt.format(new Date(msg.timestamp)));
        } else if (holder instanceof BotVH) {
            ((BotVH) holder).tvText.setText(msg.text);
            ((BotVH) holder).tvTime.setText(timeFmt.format(new Date(msg.timestamp)));
        }
    }

    @Override public int getItemCount() { return messages.size(); }

    static class UserVH extends RecyclerView.ViewHolder {
        TextView tvText, tvTime;
        UserVH(View v) {
            super(v);
            tvText = v.findViewById(R.id.tv_chat_text);
            tvTime = v.findViewById(R.id.tv_chat_time);
        }
    }

    static class BotVH extends RecyclerView.ViewHolder {
        TextView tvText, tvTime;
        BotVH(View v) {
            super(v);
            tvText = v.findViewById(R.id.tv_chat_text);
            tvTime = v.findViewById(R.id.tv_chat_time);
        }
    }

    static class TypingVH extends RecyclerView.ViewHolder {
        TypingVH(View v) { super(v); }
    }
}
