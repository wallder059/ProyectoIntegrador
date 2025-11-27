package com.example.proyectointegrador1;

import android.location.Address;
import android.location.Geocoder;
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
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class SeleccionarUbicacionActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMapClickListener {

    private MapView mapView;
    private GoogleMap googleMap;
    private TextView direccionTextView;
    private TextView coordenadasTextView;
    private MaterialButton confirmarButton;

    private LatLng ubicacionSeleccionada;
    private Marker marcador;
    private Geocoder geocoder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccionar_ubicacion);

        // Inicializar vistas
        mapView = findViewById(R.id.mapView);
        direccionTextView = findViewById(R.id.direccionTextView);
        coordenadasTextView = findViewById(R.id.coordenadasTextView);
        confirmarButton = findViewById(R.id.confirmarButton);

        // Inicializar Geocoder
        geocoder = new Geocoder(this, Locale.getDefault());

        // Configurar MapView
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        // Configurar botón de confirmar
        confirmarButton.setOnClickListener(v -> {
            if (ubicacionSeleccionada != null) {
                confirmarUbicacion();
            } else {
                Toast.makeText(this, getString(R.string.selecciona_ubicacion_primero), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        googleMap.setOnMapClickListener(this);

        // Configurar ubicación inicial (Bolivia - centro aproximado)
        LatLng bolivia = new LatLng(-16.5000, -68.1500);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(bolivia, 6));

        // Habilitar controles de zoom
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);
    }

    @Override
    public void onMapClick(LatLng point) {
        ubicacionSeleccionada = point;

        // Eliminar marcador anterior si existe
        if (marcador != null) {
            marcador.remove();
        }

        // Agregar nuevo marcador
        marcador = googleMap.addMarker(new MarkerOptions()
                .position(point)
                .title(getString(R.string.ubicacion_seleccionada)));

        // Actualizar coordenadas
        coordenadasTextView.setText(String.format(Locale.getDefault(), 
                "Lat: %.6f, Lng: %.6f", point.latitude, point.longitude));

        // Obtener dirección desde coordenadas
        obtenerDireccion(point);
    }

    private void obtenerDireccion(LatLng location) {
        try {
            List<Address> addresses = geocoder.getFromLocation(
                    location.latitude, 
                    location.longitude, 
                    1);

            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder direccion = new StringBuilder();

                // Construir dirección
                for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
                    if (i > 0) direccion.append(", ");
                    direccion.append(address.getAddressLine(i));
                }

                if (direccion.length() == 0) {
                    // Si no hay dirección completa, usar componentes
                    if (address.getThoroughfare() != null) {
                        direccion.append(address.getThoroughfare());
                    }
                    if (address.getLocality() != null) {
                        if (direccion.length() > 0) direccion.append(", ");
                        direccion.append(address.getLocality());
                    }
                    if (address.getAdminArea() != null) {
                        if (direccion.length() > 0) direccion.append(", ");
                        direccion.append(address.getAdminArea());
                    }
                    if (address.getCountryName() != null) {
                        if (direccion.length() > 0) direccion.append(", ");
                        direccion.append(address.getCountryName());
                    }
                }

                direccionTextView.setText(direccion.toString());
            } else {
                direccionTextView.setText(getString(R.string.direccion_no_disponible));
            }
        } catch (IOException e) {
            direccionTextView.setText(getString(R.string.error_obtener_direccion));
        }
    }

    private void confirmarUbicacion() {
        if (ubicacionSeleccionada != null) {
            // Obtener dirección final
            String direccion = direccionTextView.getText().toString();
            if (direccion.equals(getString(R.string.toca_el_mapa_para_seleccionar)) ||
                direccion.equals(getString(R.string.direccion_no_disponible)) ||
                direccion.equals(getString(R.string.error_obtener_direccion))) {
                direccion = String.format(Locale.getDefault(), 
                        "Lat: %.6f, Lng: %.6f", 
                        ubicacionSeleccionada.latitude, 
                        ubicacionSeleccionada.longitude);
            }

            // Crear string con coordenadas y dirección
            String ubicacionCompleta = String.format(Locale.getDefault(),
                    "%s|%.6f,%.6f", direccion, ubicacionSeleccionada.latitude, ubicacionSeleccionada.longitude);

            // Retornar resultado
            getIntent().putExtra("UBICACION", direccion);
            getIntent().putExtra("LATITUD", ubicacionSeleccionada.latitude);
            getIntent().putExtra("LONGITUD", ubicacionSeleccionada.longitude);
            getIntent().putExtra("UBICACION_COMPLETA", ubicacionCompleta);
            setResult(RESULT_OK, getIntent());
            finish();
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



