package com.izaya.lybraria.uicontroller.route

import com.izaya.lybraria.R

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.title_login
}

object DestinasiDasborAdmin : DestinasiNavigasi {
    override val route = "admin_dashboard"
    override val titleRes = R.string.nav_dashboard
}

object DestinasiMasterAdmin : DestinasiNavigasi {
    override val route = "admin_master"
    override val titleRes = R.string.nav_master
}

object DestinasiSirkulasiAdmin : DestinasiNavigasi {
    override val route = "admin_loans"
    override val titleRes = R.string.nav_circulation
}

object DestinasiDendaAdmin : DestinasiNavigasi {
    override val route = "admin_fines"
    override val titleRes = R.string.nav_fines
}

object DestinasiArsipAdmin : DestinasiNavigasi {
    override val route = "admin_archives"
    override val titleRes = R.string.nav_archives
}

object DestinasiKatalogAnggota : DestinasiNavigasi {
    override val route = "member_catalog"
    override val titleRes = R.string.nav_catalog
}

object DestinasiPinjamAnggota : DestinasiNavigasi {
    override val route = "member_loans"
    override val titleRes = R.string.nav_loans
}

object DestinasiDendaAnggota : DestinasiNavigasi {
    override val route = "member_fines"
    override val titleRes = R.string.nav_fines
}

object DestinasiArsipAnggota : DestinasiNavigasi {
    override val route = "member_archives"
    override val titleRes = R.string.nav_archives
}

object DestinasiProfilAnggota : DestinasiNavigasi {
    override val route = "member_profile"
    override val titleRes = R.string.nav_profile
}
