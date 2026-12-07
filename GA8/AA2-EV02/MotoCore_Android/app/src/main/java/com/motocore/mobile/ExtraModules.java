package com.motocore.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.motocore.mobile.data.ModuleSpec;
import com.motocore.mobile.data.MotoCoreApiClient;
import com.motocore.mobile.data.Motorcycle;
import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.json.JSONArray;
import org.json.JSONObject;

/** Módulos de gestión adicionales, aislados de los flujos principales ya comprobados. */
final class ExtraModules {
    private final Activity activity;
    private final MotoCoreApiClient api;
    private final ExecutorService executor;
    private final Supplier<String> session;
    private final Supplier<Motorcycle> selected;
    private final Runnable refresh;

    ExtraModules(Activity activity,MotoCoreApiClient api,ExecutorService executor,
                 Supplier<String> session,Supplier<Motorcycle> selected,Runnable refresh) {
        this.activity=activity; this.api=api; this.executor=executor;
        this.session=session; this.selected=selected; this.refresh=refresh;
    }
    void attach(LinearLayout panel) {
        TextView title=new TextView(activity);
        title.setText("MÁS FUNCIONES"); title.setTextColor(activity.getColor(R.color.accent));
        title.setTextSize(13); title.setPadding(0,32,0,12); panel.addView(title);
        for(ModuleSpec spec:ModuleSpec.values()) {
            Button button=new Button(activity);
            button.setText(spec.title); button.setAllCaps(false);
            button.setTextColor(activity.getColor(R.color.text_primary));
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(activity.getColor(R.color.surface_raised)));
            button.setOnClickListener(v->open(spec));
            panel.addView(button);
        }
        Button profile=new Button(activity);
        profile.setText("Mi perfil"); profile.setAllCaps(false);
        profile.setTextColor(activity.getColor(R.color.text_primary));
        profile.setBackgroundTintList(android.content.res.ColorStateList.valueOf(activity.getColor(R.color.surface_raised)));
        profile.setOnClickListener(v->profile());
        panel.addView(profile);
    }
    private AlertDialog.Builder builder() {
        return new AlertDialog.Builder(activity,android.R.style.Theme_Material_Dialog_Alert);
    }
    private boolean active(String token) {
        return !activity.isFinishing()&&!activity.isDestroyed()&&Objects.equals(token,session.get());
    }
    private void error(String message) {
        if(!activity.isFinishing()&&!activity.isDestroyed())
            builder().setTitle("MotoCore").setMessage(message==null?"No fue posible completar la operación.":message)
                .setPositiveButton("Aceptar",null).show();
    }
    private <T> void run(String token,Operation<T> operation,Consumer<T> success,Consumer<String> failure) {
        executor.execute(()->{
            try {
                T result=operation.execute();
                activity.runOnUiThread(()->{if(active(token)) success.accept(result);});
            } catch(Exception e) {
                activity.runOnUiThread(()->{if(active(token)) failure.accept(e.getMessage());});
            }
        });
    }
    private void open(ModuleSpec spec) {
        Motorcycle moto=selected.get();
        if(spec.motorcycleScoped&&moto==null) { error("Primero selecciona una motocicleta."); return; }
        String token=session.get();
        if(token==null||token.isEmpty()) {error("Inicia sesión."); return;}
        list(spec,moto==null?0:moto.id(),token);
    }
    private void list(ModuleSpec spec,long motoId,String token) {
        run(token,()->api.listModule(token,spec,motoId),rows->showList(spec,motoId,token,rows),this::error);
    }
    private void showList(ModuleSpec spec,long motoId,String token,JSONArray rows) {
        AlertDialog.Builder b=builder();
        Context ctx=b.getContext();
        LinearLayout layout=new LinearLayout(ctx); layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24,12,24,12);
        ScrollView scroll=new ScrollView(ctx); scroll.addView(layout);
        AlertDialog dialog=b.setTitle(spec.title).setView(scroll)
            .setPositiveButton("Nuevo",(d,w)->form(spec,motoId,token,null))
            .setNegativeButton("Cerrar",null).create();
        if(rows.length()==0) {
            TextView empty=new TextView(ctx); empty.setText("Sin registros."); layout.addView(empty);
        }
        for(int i=0;i<rows.length();i++) {
            JSONObject row=rows.optJSONObject(i);
            if(row==null) continue;
            StringBuilder text=new StringBuilder();
            for(ModuleSpec.Field field:spec.fields) {
                String value=row.optString(field.key,"");
                if(field.type.equals("boolean")) value=Boolean.parseBoolean(value)?"Sí":"No";
                text.append(field.label).append(": ").append(value).append("\n");
            }
            Button button=new Button(ctx); button.setAllCaps(false); button.setText(text.toString().trim());
            button.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            button.setOnClickListener(v->{dialog.dismiss(); actions(spec,motoId,token,row);});
            layout.addView(button);
        }
        dialog.show();
    }
    private void actions(ModuleSpec spec,long motoId,String token,JSONObject row) {
        builder().setTitle("Gestionar registro")
            .setItems(new String[]{"Editar","Eliminar"},(d,w)->{
                if(w==0) form(spec,motoId,token,row);
                else builder().setTitle("Confirmar eliminación")
                    .setMessage("Esta acción eliminará el registro seleccionado. Si es una motocicleta, puede afectar su historial.")
                    .setNegativeButton("Cancelar",(a,b)->list(spec,motoId,token))
                    .setPositiveButton("Eliminar",(a,b)->run(token,()->{
                        api.deleteModule(token,spec,motoId,row.optString("id"));return true;
                    },ok->afterChange(spec,motoId,token),this::error)).show();
            }).setNegativeButton("Volver",(d,w)->list(spec,motoId,token)).show();
    }
    private void afterChange(ModuleSpec spec,long motoId,String token) {
        if(spec==ModuleSpec.MOTORCYCLES||spec==ModuleSpec.MAINTENANCE) refresh.run();
        list(spec,motoId,token);
    }
    private void form(ModuleSpec spec,long motoId,String token,JSONObject original) {
        AlertDialog.Builder b=builder(); Context ctx=b.getContext();
        LinearLayout layout=new LinearLayout(ctx); layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28,12,28,16); ScrollView scroll=new ScrollView(ctx); scroll.addView(layout);
        Map<String,EditText> edits=new LinkedHashMap<>();
        Map<String,CheckBox> checks=new LinkedHashMap<>();
        for(ModuleSpec.Field field:spec.fields) {
            if(field.type.equals("boolean")) {
                CheckBox check=new CheckBox(ctx); check.setText(field.label);
                check.setChecked(original!=null&&original.optBoolean(field.key));
                checks.put(field.key,check); layout.addView(check); continue;
            }
            TextView label=new TextView(ctx); label.setText(field.label); layout.addView(label);
            EditText edit=new EditText(ctx); edit.setHint(field.label); edit.setSingleLine(true);
            edit.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(field.maxLength)});
            if(field.type.equals("year")||field.type.equals("odometer")||field.type.equals("duration"))
                edit.setInputType(InputType.TYPE_CLASS_NUMBER);
            else if(field.type.equals("amount")||field.type.equals("distance")||field.type.equals("cost"))
                edit.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
            else edit.setInputType(InputType.TYPE_CLASS_TEXT);
            String initial=original==null?"":original.optString(field.key,"");
            if(original==null) {
                if(field.type.equals("date")) initial=LocalDate.now().toString();
                if(field.type.equals("year")) initial=String.valueOf(LocalDate.now().getYear());
                if(field.type.equals("odometer")) initial=selected.get()==null?"0":String.valueOf(selected.get().odometerKm());
            }
            edit.setText(initial); edits.put(field.key,edit); layout.addView(edit);
        }
        AlertDialog dialog=b.setTitle((original==null?"Nuevo: ":"Editar: ")+spec.title).setView(scroll)
            .setNegativeButton("Cancelar",(d,w)->list(spec,motoId,token)).setPositiveButton("Guardar",null).create();
        dialog.setOnShowListener(v->{
            Button save=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(w->{
                Map<String,String> values=new LinkedHashMap<>();
                edits.forEach((key,edit)->values.put(key,edit.getText().toString()));
                checks.forEach((key,check)->values.put(key,Boolean.toString(check.isChecked())));
                JSONObject payload;
                try {payload=spec.payload(values);} catch(IllegalArgumentException e) {error(e.getMessage());return;}
                save.setEnabled(false);
                run(token,()->{
                    if(original==null) api.createModule(token,spec,motoId,payload);
                    else api.updateModule(token,spec,motoId,original.optString("id"),payload);
                    return true;
                },ok->{dialog.dismiss();afterChange(spec,motoId,token);},
                message->{save.setEnabled(true);error(message);});
            });
        });
        dialog.show();
    }
    private void profile() {
        String token=session.get();
        if(token==null||token.isEmpty()) return;
        run(token,()->api.profile(token),p->builder().setTitle("Mi perfil")
            .setMessage(p.optString("fullName")+"\n"+p.optString("email"))
            .setPositiveButton("Cerrar",null).show(),this::error);
    }
    private interface Operation<T> { T execute() throws IOException; }
}
