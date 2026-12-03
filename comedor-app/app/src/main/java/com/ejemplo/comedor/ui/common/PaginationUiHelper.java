package com.ejemplo.comedor.ui.common;

import androidx.annotation.NonNull;

import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.databinding.ViewPaginationBarBinding;

import java.util.Locale;

/**
 * Utilidad compartida para actualizar y enlazar barras de paginación en fragmentos con listados.
 */
public final class PaginationUiHelper {

    /**
     * Acción al solicitar página anterior o siguiente.
     */
    public interface PageNavigator {
        void onLoadPage(int targetPage);
    }

    private PaginationUiHelper() {
    }

    /**
     * Actualiza el texto de estado y los listeners de Anterior/Siguiente según la página actual.
     */
    public static <T> void bind(@NonNull ViewPaginationBarBinding bar,
                                  @NonNull PaginatedResult<T> pageData,
                                  @NonNull PageNavigator navigator) {
        int currentPage = pageData.getPage();
        int totalPages = pageData.getTotalPages();
        bar.textPageInfo.setText(String.format(
                Locale.getDefault(),
                "Pág. %d / %d (%d reg.)",
                currentPage,
                totalPages,
                pageData.getTotal()
        ));

        boolean canPrev = currentPage > 1;
        boolean canNext = currentPage < totalPages;

        bar.btnPagePrev.setEnabled(canPrev);
        bar.btnPagePrev.setAlpha(canPrev ? 1f : 0.45f);
        bar.btnPagePrev.setOnClickListener(v -> {
            if (canPrev) {
                navigator.onLoadPage(currentPage - 1);
            }
        });

        bar.btnPageNext.setEnabled(canNext);
        bar.btnPageNext.setAlpha(canNext ? 1f : 0.45f);
        bar.btnPageNext.setOnClickListener(v -> {
            if (canNext) {
                navigator.onLoadPage(currentPage + 1);
            }
        });
    }
}
