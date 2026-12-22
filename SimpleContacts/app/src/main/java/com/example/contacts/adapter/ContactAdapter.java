package com.example.contacts.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.contacts.R;
import com.example.contacts.model.Contact;

import java.util.ArrayList;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {
    private final List<Contact> contacts = new ArrayList<>();
    private int selectedId = -1;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Contact contact);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void updateData(List<Contact> data) {
        contacts.clear();
        if (data != null) {
            contacts.addAll(data);
        }
        notifyDataSetChanged();
    }

    public List<Contact> getContacts() {
        return new ArrayList<>(contacts);
    }

    public void setSelectedId(int id) {
        selectedId = id;
        notifyDataSetChanged();
    }

    public int getSelectedId() {
        return selectedId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.tvName.setText(contact.getName());
        holder.tvPhone.setText(contact.getPhone());

        String email = contact.getEmail();
        if (email == null || email.trim().isEmpty()) {
            holder.tvEmail.setVisibility(View.GONE);
        } else {
            holder.tvEmail.setVisibility(View.VISIBLE);
            holder.tvEmail.setText(holder.itemView.getContext()
                    .getString(R.string.label_email, email));
        }

        String hobbies = contact.getHobbies();
        if (hobbies == null || hobbies.trim().isEmpty()) {
            holder.tvHobbies.setVisibility(View.GONE);
        } else {
            holder.tvHobbies.setVisibility(View.VISIBLE);
            holder.tvHobbies.setText(holder.itemView.getContext()
                    .getString(R.string.label_hobbies, hobbies));
        }

        int bgColor = contact.getId() == selectedId
                ? R.color.selected_background : R.color.card_background;
        holder.card.setCardBackgroundColor(
                holder.itemView.getContext().getColor(bgColor));

        holder.itemView.setOnClickListener(v -> {
            setSelectedId(contact.getId());
            if (listener != null) {
                listener.onItemClick(contact);
            }
        });
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final CardView card;
        final TextView tvName;
        final TextView tvPhone;
        final TextView tvEmail;
        final TextView tvHobbies;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card_contact);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPhone = itemView.findViewById(R.id.tv_phone);
            tvEmail = itemView.findViewById(R.id.tv_email);
            tvHobbies = itemView.findViewById(R.id.tv_hobbies);
        }
    }
}
