package com.example.proyectointegrador1;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SeleccionarAreaActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMapClickListener {

    private MapView mapView;
    private GoogleMap googleMap;
    private TextView areaTextView;
    private TextView puntosTextView;
    private MaterialButton confirmarButton;
    private MaterialButton limpiarButton;

    private List<LatLng> puntosPoligono;
    private List<Marker> marcadores;
    private Polygon poligono;
    private double areaMetrosCuadrados = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccionar_area);

        // Inicializar vistas
        mapView = findViewById(R.id.mapView);
        areaTextView = findViewById(R.id.areaTextView);
        puntosTextView = findViewById(R.id.puntosTextView);
        confirmarButton = findViewById(R.id.confirmarButton);
        limpiarButton = findViewById(R.id.limpiarButton);

        // Inicializar listas
        puntosPoligono = new ArrayList<>();
        marcadores = new ArrayList<>();

        // Configurar MapView
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        // Configurar botones
        confirmarButton.setOnClickListener(v -> {
            if (puntosPoligono.size() >= 3) {
                confirmarArea();
            } else {
                Toast.makeText(this, "Necesitas al menos 3 puntos para formar un área", Toast.LENGTH_SHORT).show();
            }
        });

        limpiarButton.setOnClickListener(v -> limpiarPoligono());
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        googleMap.setOnMapClickListener(this);

        // Configurar ubicación inicial (Bolivia - centro aproximado)
        LatLng bolivia = new LatLng(-16.5000, -68.1500);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(bolivia, 12));

        // Habilitar controles de zoom
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);
    }

    @Override
    public void onMapClick(LatLng point) {
        // Agregar punto al polígono
        puntosPoligono.add(point);

        // Agregar marcador
        Marker marker = googleMap.addMarker(new MarkerOptions()
                .position(point)
                .title("Punto " + puntosPoligono.size()));
        marcadores.add(marker);

        // Actualizar polígono si hay al menos 3 puntos
        if (puntosPoligono.size() >= 3) {
            actualizarPoligono();
            calcularArea();
        } else {
            actualizarTextoPuntos();
        }
    }

    private void actualizarPoligono() {
        // Eliminar polígono anterior si existe
        if (poligono != null) {
            poligono.remove();
        }

        // Crear nuevo polígono
        PolygonOptions polygonOptions = new PolygonOptions()
                .addAll(puntosPoligono)
                .strokeColor(0xFF2196F3)
                .fillColor(0x332196F3)
                .strokeWidth(3);

        poligono = googleMap.addPolygon(polygonOptions);
    }

    private void calcularArea() {
        if (puntosPoligono.size() < 3) {
            areaMetrosCuadrados = 0;
            return;
        }

        // Usar la fórmula del shoelace (fórmula de Gauss) para calcular el área
        // Para coordenadas geográficas, necesitamos usar la fórmula esférica
        areaMetrosCuadrados = calcularAreaEsferica(puntosPoligono);
        
        // Convertir a hectáreas (1 hectárea = 10,000 m²)
        double areaHectareas = areaMetrosCuadrados / 10000.0;

        // Actualizar texto
        actualizarTextoArea(areaMetrosCuadrados, areaHectareas);
        actualizarTextoPuntos();
    }

    /**
     * Calcula el área de un polígono en metros cuadrados usando la fórmula esférica
     * (fórmula de Gauss para coordenadas geográficas en una esfera)
     */
    private double calcularAreaEsferica(List<LatLng> puntos) {
        if (puntos.size() < 3) return 0;

        // Radio de la Tierra en metros
        final double RADIO_TIERRA = 6378137.0; // metros

        double area = 0;
        int n = puntos.size();

        // Fórmula del shoelace esférico (spherical excess)
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            
            double lat1 = Math.toRadians(puntos.get(i).latitude);
            double lon1 = Math.toRadians(puntos.get(i).longitude);
            double lat2 = Math.toRadians(puntos.get(j).latitude);
            double lon2 = Math.toRadians(puntos.get(j).longitude);

            // Diferencia de longitudes
            double dLon = lon2 - lon1;
            
            // Calcular usando la fórmula esférica
            area += dLon * (2 + Math.sin(lat1) + Math.sin(lat2));
        }

        // El área esférica en radianes al cuadrado, convertir a metros cuadrados
        area = Math.abs(area * RADIO_TIERRA * RADIO_TIERRA / 2.0);
        
        // Asegurar que el área sea positiva
        return Math.max(0, area);
    }

    private void actualizarTextoArea(double metrosCuadrados, double hectareas) {
        String texto = String.format(Locale.getDefault(),
                "Área: %.2f m² (%.4f hectáreas)",
                metrosCuadrados, hectareas);
        areaTextView.setText(texto);
    }

    private void actualizarTextoPuntos() {
        String texto = String.format(Locale.getDefault(),
                "Puntos seleccionados: %d", puntosPoligono.size());
        puntosTextView.setText(texto);
    }

    private void limpiarPoligono() {
        // Eliminar todos los marcadores
        for (Marker marker : marcadores) {
            marker.remove();
        }
        marcadores.clear();

        // Eliminar polígono
        if (poligono != null) {
            poligono.remove();
            poligono = null;
        }

        // Limpiar lista de puntos
        puntosPoligono.clear();

        // Actualizar textos
        areaTextView.setText("Área: 0.00 m² (0.0000 hectáreas)");
        actualizarTextoPuntos();
    }

    private void confirmarArea() {
        if (puntosPoligono.size() >= 3 && areaMetrosCuadrados > 0) {
            double areaHectareas = areaMetrosCuadrados / 10000.0;
            
            // Retornar resultado
            getIntent().putExtra("AREA_M2", areaMetrosCuadrados);
            getIntent().putExtra("AREA_HECTAREAS", areaHectareas);
            getIntent().putExtra("PUNTOS_COUNT", puntosPoligono.size());
            setResult(RESULT_OK, getIntent());
            finish();
        } else {
            Toast.makeText(this, "No se pudo calcular el área", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }
}

