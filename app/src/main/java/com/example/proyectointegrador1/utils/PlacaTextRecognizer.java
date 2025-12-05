package com.example.proyectointegrador1.utils;

import android.graphics.Bitmap;
import android.net.Uri;
import android.content.Context;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;

/**
 * Utilidad para reconocer texto (placas) en imágenes usando ML Kit
 */
public class PlacaTextRecognizer {
    private TextRecognizer recognizer;
    
    public PlacaTextRecognizer() {
        // Inicializar el reconocedor de texto
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
    }
    
    /**
     * Reconoce texto en una imagen desde un Bitmap
     * @param bitmap Imagen como Bitmap
     * @param callback Callback para recibir el texto reconocido o error
     */
    public void recognizeText(Bitmap bitmap, TextRecognitionCallback callback) {
        try {
            InputImage image = InputImage.fromBitmap(bitmap, 0);
            recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String recognizedText = visionText.getText();
                    if (recognizedText != null && !recognizedText.trim().isEmpty()) {
                        callback.onSuccess(recognizedText);
                    } else {
                        callback.onError("No se detectó texto en la imagen");
                    }
                })
                .addOnFailureListener(e -> {
                    callback.onError("Error al reconocer texto: " + e.getMessage());
                });
        } catch (Exception e) {
            callback.onError("Error al procesar imagen: " + e.getMessage());
        }
    }
    
    /**
     * Reconoce texto en una imagen desde una URI
     * @param context Contexto de la aplicación
     * @param imageUri URI de la imagen
     * @param callback Callback para recibir el texto reconocido o error
     */
    public void recognizeTextFromUri(Context context, Uri imageUri, TextRecognitionCallback callback) {
        try {
            InputImage image = InputImage.fromFilePath(context, imageUri);
            recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String recognizedText = visionText.getText();
                    if (recognizedText != null && !recognizedText.trim().isEmpty()) {
                        callback.onSuccess(recognizedText);
                    } else {
                        callback.onError("No se detectó texto en la imagen");
                    }
                })
                .addOnFailureListener(e -> {
                    callback.onError("Error al reconocer texto: " + e.getMessage());
                });
        } catch (IOException e) {
            callback.onError("Error al leer imagen: " + e.getMessage());
        }
    }
    
    /**
     * Limpia los recursos del reconocedor
     */
    public void close() {
        if (recognizer != null) {
            recognizer.close();
        }
    }
    
    /**
     * Interfaz para callbacks de reconocimiento de texto
     */
    public interface TextRecognitionCallback {
        void onSuccess(String recognizedText);
        void onError(String error);
    }
}





