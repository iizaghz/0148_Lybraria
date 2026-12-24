package com.izaya.lybraria.uicontroller.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.izaya.lybraria.AplikasiLybraria

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val container = aplikasiLybraria().container
            LoginViewModel(container.repositoryLybraria, container.sessionManager)
        }
        initializer {
            val container = aplikasiLybraria().container
            DashboardViewModel(
                container.repositoryLybraria,
                container.localArchiveManager,
                container.sessionManager,
                container.json
            )
        }
        initializer {
            BukuViewModel(aplikasiLybraria().container.repositoryLybraria)
        }
        initializer {
            KategoriViewModel(aplikasiLybraria().container.repositoryLybraria)
        }
        initializer {
            AnggotaViewModel(aplikasiLybraria().container.repositoryLybraria)
        }
        initializer {
            val container = aplikasiLybraria().container
            PeminjamanViewModel(
                container.repositoryLybraria,
                container.localArchiveManager,
                container.sessionManager,
                container.json
            )
        }
        initializer {
            val container = aplikasiLybraria().container
            DendaViewModel(
                container.repositoryLybraria,
                container.localArchiveManager,
                container.sessionManager,
                container.json
            )
        }
        initializer {
            val container = aplikasiLybraria().container
            ArsipViewModel(container.localArchiveManager, container.sessionManager)
        }
    }
}

fun CreationExtras.aplikasiLybraria(): AplikasiLybraria =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiLybraria)
