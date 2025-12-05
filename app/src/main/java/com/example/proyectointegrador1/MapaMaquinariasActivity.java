package com.example.proyectointegrador1;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.services.ApiMachineService;
import com.example.proyectointegrador1.utils.BottomBarHelper;
import com.example.proyectointegrador1.utils.ModelConverter;
import com.example.proyectointegrador1.utils.SessionManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MapaMaquinariasActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private MapView mapView;
    private GoogleMap googleMap;
    private ProgressBar progressBar;
    private FloatingActionButton myLocationButton;
    private FusedLocationProviderClient fusedLocationClient;
    private Geocoder geocoder;
    private ApiMachineService apiMachineService;
    
    private Map<Marker, Maquinaria> markerMaquinariaMap;
    private LatLng currentLocation;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa_maquinarias);

        // Inicializar servicios
        sessionManager = new SessionManager(this);
        ApiClient.init(this); // Inicializar API Client
        apiMachineService = new ApiMachineService(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        geocoder = new Geocoder(this, Locale.getDefault());
        markerMaquinariaMap = new HashMap<>();

        // Inicializar vistas
        progressBar = findViewById(R.id.progressBar);
        myLocationButton = findViewById(R.id.myLocationButton);
        mapView = findViewById(R.id.mapView);
        
        // Configurar toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Configurar botón de ubicación
        myLocationButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                centrarEnUbicacionActual();
            }
        });

        // Configurar MapView
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        // Solicitar permisos de ubicación
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            obtenerUbicacionActual();
        }

        // Configurar barra inferior de navegación
        BottomBarHelper.setupBottomBarNavigation(this, sessionManager, "MapaMaquinariasActivity");
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        googleMap.setOnMarkerClickListener(this);

        // Habilitar controles
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false); // Usaremos nuestro botón

        // Solicitar permiso para mostrar ubicación actual
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            obtenerUbicacionActual();
        }

        // Cargar maquinarias
        cargarMaquinarias();
    }

    private void obtenerUbicacionActual() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        progressBar.setVisibility(View.GONE);
                        if (location != null) {
                            currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                            centrarEnUbicacionActual();
                        } else {
                            // Si no hay ubicación, usar ubicación por defecto (Bolivia)
                            currentLocation = new LatLng(-16.5000, -68.1500);
                            if (googleMap != null) {
                                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 6));
                            }
                            Toast.makeText(MapaMaquinariasActivity.this, 
                                    "No se pudo obtener tu ubicación. Mostrando mapa general.", 
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void centrarEnUbicacionActual() {
        if (currentLocation != null && googleMap != null) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12));
        } else {
            obtenerUbicacionActual();
        }
    }

    private void cargarMaquinarias() {
        // Obtener todas las máquinas usando la API (sin filtros)
        apiMachineService.searchMachines(null, null, null, null, new ApiMachineService.MachinesCallback() {
            @Override
            public void onSuccess(List<com.example.proyectointegrador1.api.models.dto.MachineDetailDto> machines) {
                // Convertir DTOs a modelos antiguos
                List<Maquinaria> maquinarias = ModelConverter.toMaquinariaList(machines);
                mostrarMaquinariasEnMapa(maquinarias);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MapaMaquinariasActivity.this, 
                        "Error al cargar maquinarias: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarMaquinariasEnMapa(List<Maquinaria> maquinarias) {
        if (googleMap == null) return;

        for (Maquinaria maquinaria : maquinarias) {
            if (maquinaria.getUbicacion() != null && !maquinaria.getUbicacion().isEmpty()) {
                LatLng ubicacion = obtenerCoordenadasDesdeDireccion(maquinaria.getUbicacion());
                if (ubicacion != null) {
                    Marker marker = googleMap.addMarker(new MarkerOptions()
                            .position(ubicacion)
                            .title(maquinaria.getNombre())
                            .snippet(maquinaria.getCategoria() + " - " + 
                                    String.format(Locale.getDefault(), "$%.2f", maquinaria.getPrecioPorDia()))
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));
                    
                    markerMaquinariaMap.put(marker, maquinaria);
                }
            }
        }

        // Si hay ubicación actual, ajustar cámara para mostrar todas las maquinarias
        if (currentLocation != null && !maquinarias.isEmpty()) {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 10));
        }
    }

    private LatLng obtenerCoordenadasDesdeDireccion(String direccion) {
        try {
            List<Address> addresses = geocoder.getFromLocationName(direccion, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                return new LatLng(address.getLatitude(), address.getLongitude());
            }
        } catch (IOException e) {
            android.util.Log.e("MapaMaquinarias", "Error geocodificando: " + direccion, e);
        }
        return null;
    }

    @Override
    public boolean onMarkerClick(Marker marker) {
        Maquinaria maquinaria = markerMaquinariaMap.get(marker);
        if (maquinaria != null) {
            // Mostrar información y permitir ir al detalle
            Intent intent = new Intent(this, DetalleMaquinariaActivity.class);
            intent.putExtra("MAQUINARIA_ID", maquinaria.getId());
            startActivity(intent);
            return true;
        }
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (googleMap != null) {
                    googleMap.setMyLocationEnabled(true);
                }
                obtenerUbicacionActual();
            } else {
                Toast.makeText(this, "Se necesita permiso de ubicación para mostrar tu posición", 
                        Toast.LENGTH_SHORT).show();
                // Usar ubicación por defecto
                currentLocation = new LatLng(-16.5000, -68.1500);
                if (googleMap != null) {
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 6));
                }
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
        // Actualizar barra de navegación por si cambió el estado
        if (sessionManager != null) {
            BottomBarHelper.setupBottomBarNavigation(this, sessionManager, "MapaMaquinariasActivity");
        }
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
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

