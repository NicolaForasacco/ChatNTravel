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
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.UserItem;


public class ProfilesListAdapter extends RecyclerView.Adapter<ProfilesListAdapter.MyViewHolder> {

    public List<UserItem>           data = Collections.emptyList();
    private LayoutInflater          inflater;
    private Context                 context;
    private int                     layout_resource;
    private OnItemClickListener     mOnItemCLickListener;

    public ProfilesListAdapter(Context context, List<UserItem> data,int layout_resource) {
        this.context            =   context;
        inflater                =   LayoutInflater.from(context);
        this.data               =   data;
        this.layout_resource    =   layout_resource;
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

    public void insert(UserItem u){
        if(data.size() == 0){
            data = new ArrayList<UserItem>();
            data.add(u);
        }else
            data.add(u);

    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        UserItem current = data.get(position);
        holder.contactName.setText(current.getName());
        holder.country.setText(current.getCountry());

        if(current.thumbnailIsNotNull())
            holder.contactImage.setImageBitmap(Utility.getBitmap(current.getThumbnail()));
        else
            holder.contactImage.setImageResource(R.drawable.hoc);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener,View.OnLongClickListener{

        ImageView   contactImage;
        TextView    contactName,
                    country;

        public MyViewHolder(View itemView) {
            super(itemView);

            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);

            contactName     =   (TextView)itemView.findViewById(R.id.title);
            country         =   (TextView)itemView.findViewById(R.id.subtitle);
            contactImage    =   (ImageView)itemView.findViewById(R.id.img);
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
