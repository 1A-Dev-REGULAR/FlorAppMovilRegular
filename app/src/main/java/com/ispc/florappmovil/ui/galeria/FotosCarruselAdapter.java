package com.ispc.florappmovil.ui.galeria;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.ispc.florappmovil.R;

import java.util.List;

public class FotosCarruselAdapter extends RecyclerView.Adapter<FotosCarruselAdapter.FotoViewHolder> {

    private static final int VUELTAS = 1000;

    private final List<String> urlsFotos;
    private final Runnable alTocarFoto;

    public FotosCarruselAdapter(List<String> urlsFotos, Runnable alTocarFoto) {
        this.urlsFotos = urlsFotos;
        this.alTocarFoto = alTocarFoto;
    }

    // Cantidad real de fotos de la ficha
    public int getCantidadFotos() {
        return urlsFotos.size();
    }

    // Posición de arranque: la primera foto, en la mitad de las vueltas,
    // para poder deslizar hacia los dos lados
    public int getPosicionInicial() {
        return urlsFotos.size() * (VUELTAS / 2);
    }

    @NonNull
    @Override
    public FotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_foto_carrusel, parent, false);
        return new FotoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull FotoViewHolder holder, int posicion) {
        int posicionReal = posicion % urlsFotos.size();
        String url = urlsFotos.get(posicionReal);

        if (url.isEmpty()) {
            // Ficha sin fotos: imagen de reemplazo
            holder.imagen.setImageResource(R.drawable.ic_launcher_foreground);
        } else {
            Glide.with(holder.imagen)
                    .load(url)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(holder.imagen);
        }

        // Lo que lee TalkBack: "Fotografía de especie, 2 de 3"
        String descripcion = holder.imagen.getContext().getString(R.string.cd_imagen_ficha);
        if (urlsFotos.size() > 1) {
            descripcion += ", " + (posicionReal + 1) + " de " + urlsFotos.size();
        }
        holder.imagen.setContentDescription(descripcion);

        holder.imagen.setOnClickListener(v -> alTocarFoto.run());
    }

    @Override
    public int getItemCount() {
        return urlsFotos.size() > 1 ? urlsFotos.size() * VUELTAS : urlsFotos.size();
    }

    static class FotoViewHolder extends RecyclerView.ViewHolder {
        final ShapeableImageView imagen;

        FotoViewHolder(@NonNull View vista) {
            super(vista);
            imagen = vista.findViewById(R.id.imgFotoCarrusel);
            // Esquinas de arriba redondeadas (20dp, igual que la tarjeta)
            float radio = 20 * vista.getResources().getDisplayMetrics().density;
            imagen.setShapeAppearanceModel(ShapeAppearanceModel.builder()
                    .setTopLeftCorner(CornerFamily.ROUNDED, radio)
                    .setTopRightCorner(CornerFamily.ROUNDED, radio)
                    .build());
        }
    }
}