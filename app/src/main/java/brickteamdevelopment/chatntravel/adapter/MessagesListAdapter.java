package brickteamdevelopment.chatntravel.adapter;

import android.content.Context;
import android.support.annotation.DrawableRes;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.MessageItem;
import brickteamdevelopment.chatntravel.model.UserItem;


public class MessagesListAdapter extends RecyclerView.Adapter<MessagesListAdapter.MyViewHolder> {

    public List<MessageItem>        data = Collections.emptyList();
    private LayoutInflater          inflater;
    private Context                 context;
    private OnItemClickListener     mOnItemCLickListener;

    public interface OnItemClickListener {
        public void onItemClick(View view, int position);
        public void onLongItemClick(View view, int position);
    }

    public MessagesListAdapter(Context context, List<MessageItem> data) {
        this.context    =   context;
        inflater        =   LayoutInflater.from(context);
        this.data       =   data;
    }

    public void setOnItemCLickListener(OnItemClickListener onItemClickListener){
        mOnItemCLickListener = onItemClickListener;
    }

    public void delete(int position) {
        data.remove(position);
        notifyItemRemoved(position);
    }

    public void setSended(int idMessage){
        for(int i = 0; i < data.size(); i++)
            if(data.get(i).getIdMessage() == idMessage)
                data.get(i).setSended(true);
    }

    public int insert(MessageItem m){
        if(data.size() == 0){
            data = new ArrayList<MessageItem>();
            data.add(m);
        }else
            data.add(m);

        return data.size() - 1;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view;

        if(viewType == 0)    // se il messaggio è inviato dall'utente stesso
            view = inflater.inflate(R.layout.message_sent_row, parent, false);
        else
            view = inflater.inflate(R.layout.message_group_row, parent, false);

        MyViewHolder holder = new MyViewHolder(view);

        return holder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {

        MessageItem current = data.get(position);
        if(current.getIdSender() != current.getIdChat()) // Se il messaggio è stato inviato dall'utente 
            if(current.getSended())  // Se è stato spedito
               holder.messageState.setText(context.getResources().getString(R.string.delivered));

        holder.messageText.setText(current.getText());
        holder.messageTime.setText(Utility.getTimeStamp(current.getSendedAt()));
    }

    @Override
    public int getItemViewType(int position) {
        if(data.get(position).getIdSender() == data.get(position).getIdChat())
            return 1;
        else
           return 0;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        MyViewHolder holder;
        if(convertView == null){

            convertView         =   LayoutInflater.from(context).inflate(R.layout.message_sent_row, null);
            holder              =   new MyViewHolder(convertView);
            holder.messageText  =   (TextView)convertView.findViewById(R.id.textView_messageText);
            holder.messageTime  =   (TextView)convertView.findViewById(R.id.textView_messageTime);
            holder.messageState =   (TextView)convertView.findViewById(R.id.messageState);
            convertView.setTag("holder");
        }
        else
            holder = (MyViewHolder) convertView.getTag();

        return holder.itemView;
    }


    @Override
    public int getItemCount() {
        return data.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener,View.OnLongClickListener {

        TextView    messageText,
                    messageTime,
                    messageState;

        public MyViewHolder(View itemView) {
            super(itemView);

            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);

            messageText     =   (TextView)itemView.findViewById(R.id.textView_messageText);
            messageTime     =   (TextView)itemView.findViewById(R.id.textView_messageTime);
            messageState    =   (TextView)itemView.findViewById(R.id.messageState);
        }

        @Override
        public void onClick(View v) {
            if(mOnItemCLickListener!=null) {
                //mOnItemCLickListener.onItemClick(v,getPosition());
            }
        }

        @Override
        public boolean onLongClick(View v) {
            if(mOnItemCLickListener!=null) {
                //mOnItemCLickListener.onLongItemClick(v,getPosition());
            }
            return true;
        }
    }
}
