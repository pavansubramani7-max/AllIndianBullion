package com.aib.allindianbullion.ui.chat;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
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

    private static final int VIEW_USER   = 0;
    private static final int VIEW_BOT    = 1;
    private static final int VIEW_TYPING = 2;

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
            UserVH h = (UserVH) holder;
            h.tvText.setText(msg.text);
            h.tvTime.setText(timeFmt.format(new Date(msg.timestamp)));
            animate3D(h.itemView, true);

        } else if (holder instanceof BotVH) {
            BotVH h = (BotVH) holder;
            h.tvText.setText(msg.text);
            h.tvTime.setText(timeFmt.format(new Date(msg.timestamp)));
            animate3D(h.itemView, false);

        } else if (holder instanceof TypingVH) {
            animateTypingDots((TypingVH) holder);
        }
    }

    // ── 3D slide + scale + fade entry animation ───────────────────────────
    private void animate3D(View v, boolean fromRight) {
        v.setAlpha(0f);
        v.setScaleX(0.85f);
        v.setScaleY(0.85f);
        v.setTranslationX(fromRight ? 80f : -80f);
        v.setTranslationZ(0f);

        AnimatorSet set = new AnimatorSet();
        ObjectAnimator alpha  = ObjectAnimator.ofFloat(v, "alpha",        0f, 1f).setDuration(320);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(v, "scaleX",       0.85f, 1f).setDuration(350);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(v, "scaleY",       0.85f, 1f).setDuration(350);
        ObjectAnimator transX = ObjectAnimator.ofFloat(v, "translationX", fromRight ? 80f : -80f, 0f).setDuration(350);
        ObjectAnimator transZ = ObjectAnimator.ofFloat(v, "translationZ", 0f, 12f).setDuration(200);

        scaleX.setInterpolator(new OvershootInterpolator(1.2f));
        scaleY.setInterpolator(new OvershootInterpolator(1.2f));
        transX.setInterpolator(new OvershootInterpolator(1.0f));

        set.playTogether(alpha, scaleX, scaleY, transX, transZ);
        set.start();
    }

    // ── Bouncing dot animation for typing indicator ───────────────────────
    private void animateTypingDots(TypingVH h) {
        View dot1 = h.itemView.findViewById(R.id.dot1);
        View dot2 = h.itemView.findViewById(R.id.dot2);
        View dot3 = h.itemView.findViewById(R.id.dot3);
        if (dot1 == null || dot2 == null || dot3 == null) return;

        bounceDot(dot1, 0);
        bounceDot(dot2, 180);
        bounceDot(dot3, 360);
    }

    private void bounceDot(View dot, long delay) {
        ObjectAnimator up = ObjectAnimator.ofFloat(dot, "translationY", 0f, -10f, 0f);
        up.setDuration(600);
        up.setStartDelay(delay);
        up.setRepeatCount(ObjectAnimator.INFINITE);
        up.setRepeatMode(ObjectAnimator.RESTART);
        up.setInterpolator(new OvershootInterpolator(2f));
        up.start();

        ObjectAnimator scale = ObjectAnimator.ofFloat(dot, "scaleX", 1f, 1.4f, 1f);
        scale.setDuration(600);
        scale.setStartDelay(delay);
        scale.setRepeatCount(ObjectAnimator.INFINITE);
        scale.setRepeatMode(ObjectAnimator.RESTART);
        scale.start();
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
