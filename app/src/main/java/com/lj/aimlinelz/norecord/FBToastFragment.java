package com.lj.aimlinelz.norecord;

import android.app.Fragment;
import android.content.res.XmlResourceParser;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.aimline.pro.client.core.PCore;
import com.lj.aimlinelz.R;

public class FBToastFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        final XmlResourceParser parser = PCore.get().getContext().getResources().getLayout(R.layout.toast);
        try {
            return inflater.inflate(parser, container, false);
        } finally {
            parser.close();
        }
    }


    private String descString() {
        return "First login to facebook\nPlease Close and Reopen AimLine!!";
    }

    public Html.ImageGetter getImageGetterInstance() {
        Html.ImageGetter imgGetter = new Html.ImageGetter() {
            @Override
            public Drawable getDrawable(String source) {
                int id = Integer.parseInt(source);
                Drawable d =
                        PCore.get().getContext().getResources().getDrawable(id);
                int wdp = dip2px(20);
                int hdp = dip2px(20);
                d.setBounds(0, 0, wdp, hdp);
                return d;
            }
        };
        return imgGetter;
    }

    public static int dip2px(float dpValue) {
        final float scale = PCore.get().getContext().getResources()
                .getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setBackgroundColor(Color.parseColor("#ccff0000"));
        TextView textView = (TextView) view;
        textView.setTextSize(25);
        //textView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        textView.setPadding(20, 20, 30, 20);
        textView.setText(Html.fromHtml(descString(), getImageGetterInstance(),
                null));
    }
}
