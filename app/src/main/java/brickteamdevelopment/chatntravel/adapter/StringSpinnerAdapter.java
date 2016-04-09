package brickteamdevelopment.chatntravel.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import brickteamdevelopment.chatntravel.R;

/**
 * Created by Strike on 01/04/2016.
 */
public class StringSpinnerAdapter extends BaseAdapter {
    private final Context context;
    private final LayoutInflater inflater;
    public List<String> mItems = new ArrayList<>();

    public StringSpinnerAdapter(Context context){
        this.context=context;
        inflater = LayoutInflater.from(context);
    }
    public void clear() {
        mItems.clear();
    }
    public void addItem(String yourObject) {
        mItems.add(yourObject);
    }
    public void addItems(List<String> yourObjectList) {
        mItems.addAll(yourObjectList);
    }

    @Override
    public int getCount() {
        return mItems.size();
    }
    @Override
    public Object getItem(int position) {
        return mItems.get(position);
    }
    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getDropDownView(int position, View view, ViewGroup parent) {
        if (view == null || !view.getTag().toString().equals("DROPDOWN")) {
            view = inflater.inflate(R.layout.login_spinner_item_dropdown, parent, false);
            view.setTag("DROPDOWN");


        }

        TextView textView = (TextView) view.findViewById(R.id.textView_nation_dropdown);
        textView.setText(getTitle(position));

        return view;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        if (view == null || !view.getTag().toString().equals("NON_DROPDOWN")) {
            view = inflater.inflate(R.layout.
                    login_spinner_item, parent, false);
            view.setTag("NON_DROPDOWN");
        }
        TextView textView = (TextView) view.findViewById(R.id.textView_nation);
        textView.setText(getTitle(position));
        return view;
    }

    public String getTitle(int position) {
        return position >= 0 && position < mItems.size() ? mItems.get(position) : "";
    }

    public int getElementPosition(String country){
        for(int i=0;i<mItems.size();i++){
            if(country.compareTo(mItems.get(i))==0){
                return i;
            }
        }
        return 0;
    }

}
