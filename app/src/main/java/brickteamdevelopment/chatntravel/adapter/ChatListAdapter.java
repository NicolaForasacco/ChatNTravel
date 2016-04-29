package brickteamdevelopment.chatntravel.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.activity.ChatActivity;
import brickteamdevelopment.chatntravel.helper.SessionManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.ChatItem;
import brickteamdevelopment.chatntravel.model.UserItem;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.MyViewHolder> {

    public List<ChatItem>           data = Collections.emptyList();
    private LayoutInflater          inflater;
    private Context                 context;
    private int                     layout_resource;
    private OnItemClickListener     mOnItemCLickListener;
    private SessionManager          sessionManager;

    public ChatListAdapter(Context context, List<ChatItem> data,int layout_resource) {
        this.context            =   context;
        inflater                =   LayoutInflater.from(context);
        this.data               =   data;
        this.layout_resource    =   layout_resource;
        sessionManager          =   new SessionManager(context);
    }

    public void setOnItemCLickListener(OnItemClickListener onItemClickListener){
        mOnItemCLickListener = onItemClickListener;
    }

    public void delete(int position) {
        data.remove(position);
        notifyItemRemoved(position);
    }

    public interface OnItemClickListener {
        public void onItemClick(View view, int position);
        public void onLongItemClick(View view, int position);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view           =   inflater.inflate(layout_resource,
                                                    parent,
                                                    false);

        MyViewHolder holder =   new MyViewHolder(view);
        return holder;
    }

    public void insert(ChatItem u, int p){

        if(data.size() == 0){
            data = new ArrayList<ChatItem>();
            data.add(p, u);
        }else
            data.add(p, u);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {

        ChatItem current = data.get(position);

        holder.contactName.setText(current.getRecipientName());
        holder.lastMessage.setText(current.getLastMessage());
        holder.timestap.setText(Utility.getTimeStamp(current.getLastSendedAt()));

        int notNumber = sessionManager.getNotificationNumber(current.getIdRecipient());

        if(notNumber != 0){
            holder.count.setVisibility(View.VISIBLE);
            holder.count.setText(String.valueOf(notNumber));
        }

        if(current.thumbnailIsNotNull())
            holder.contactImage.setImageBitmap(Utility.getBitmap(current.getThumbnail()));
        else
            holder.contactImage.setImageResource(R.drawable.hoc);
    }

    @Override
    public long getItemId(int position) {
        return super.getItemId(position);
    }

    @Override
    public int getItemCount() { return data.size(); }

    class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener,View.OnLongClickListener{

        ImageView   contactImage;
        TextView    contactName,
                    lastMessage,
                    count,
                    timestap;

        public MyViewHolder(View itemView) {
            super(itemView);

            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);

            contactName     =   (TextView)itemView.findViewById(R.id.title);
            lastMessage     =   (TextView)itemView.findViewById(R.id.subtitle);
            contactImage    =   (ImageView)itemView.findViewById(R.id.img);
            count           =   (TextView)itemView.findViewById(R.id.count);
            timestap        =   (TextView)itemView.findViewById(R.id.timestamp);
        }
        @Override
        public void onClick(View v) {
            if(mOnItemCLickListener != null) {
                mOnItemCLickListener.onItemClick(v,getPosition());
            }
        }

        @Override
        public boolean onLongClick(View v) {
            mOnItemCLickListener.onLongItemClick(v,getPosition());
            return true;
        }
    }
}
