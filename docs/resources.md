# `res/` - what the app looks like

Folder: [app/src/main/res/](../app/src/main/res/)

Java reaches these files through `R`: `R.layout.activity_login`, `R.id.btnLogin`, `R.string.app_name`.
XML files use `@`: `@string/app_name`, `@color/accent`.

## `layout/` - screens

| File | Used by |
|---|---|
| `activity_login.xml` | `LoginActivity` |
| `activity_register.xml` | `RegisterActivity` |
| `activity_accueil.xml` | `AccueilActivity` |
| `activity_liste_avocats.xml` | `ListeAvocatsActivity` |
| `activity_profil_avocat.xml` | `ProfilAvocatActivity` |
| `activity_reservation.xml` | `ReservationActivity` |
| `activity_confirmation_rdv.xml` | `ConfirmationRdvActivity` |
| `activity_mes_rendez_vous.xml` | `MesRendezVousActivity` |
| `activity_consultation.xml` | `ConsultationActivity` |
| `activity_avis.xml` | `AvisActivity` |
| `activity_profil_utilisateur.xml` | `ProfilUtilisateurActivity` |
| `activity_espace.xml` | `AvocatAccueilActivity` **and** `AdminAccueilActivity` |
| `activity_ajouter_admin.xml` | `AjouterAdminActivity` |

## `layout/` - pieces

| File | What it is | Used by |
|---|---|---|
| `item_avocat.xml` | a lawyer card | `AvocatAdapter` |
| `item_rendez_vous.xml` | an appointment card | `RendezVousAdapter`, `DemandeAdapter` |
| `item_message_sent.xml` | my chat bubble | `MessageAdapter` |
| `item_message_received.xml` | the other person's bubble | `MessageAdapter` |
| `item_ligne.xml` | title + detail row | `LigneAdapter` |
| `item_avis.xml` | a review | `AvisActivity.afficherAvis()` |
| `layout_search_bar.xml` | search field and filter button | included in the home and lawyer list layouts |
| `dialog_mot_de_passe.xml` | password change form | `ProfilUtilisateurActivity` |

Changing a shared file (`activity_espace`, `item_rendez_vous`, `layout_search_bar`) affects every screen that uses it.

## `menu/` - bottom bars

| File | Role | Tabs |
|---|---|---|
| `bottom_nav.xml` | client | Accueil, Rendez-vous, Profil |
| `nav_avocat.xml` | lawyer | Demandes, Agenda, Historique, Profil |
| `nav_admin.xml` | admin | Comptes, Rendez-vous, Profil |

They are loaded by `BarreNavigation` and by the home screens.

## `values/` - texts, colours, sizes

| File | Contains |
|---|---|
| `strings.xml` | texts of F1, F2, F3, the client tabs, and the `specialites` list |
| `strings_f4.xml` | lawyer profile |
| `strings_f5.xml` | booking and confirmation |
| `strings_f6_f7.xml` | my appointments and consultation |
| `strings_f8_f9.xml` | user profile and reviews |
| `colors.xml` | the palette: `accent` (client blue), `avocat` (green), `admin` (burgundy), status badge colours |
| `dimens.xml` | text sizes and border width |
| `styles.xml` | shared styles: section titles, speciality tiles, Client/Avocat switch, `FilterChip` |
| `styles_f8_f9.xml` | profile rows and statistics, large stars |
| `themes.xml` | general theme, plus `Theme.MohamiPick.Avocat` and `Theme.MohamiPick.Admin`, which change the main colour |

Some texts, mainly error messages and dialogs, are written directly in the Java code rather than in these files.

The manifest gives each home screen its theme. `ProfilUtilisateurActivity` chooses it in Java, because all roles share it.

**Adding a speciality** means changing `strings.xml` (the text and the `specialites` list), `activity_liste_avocats.xml` (a chip),
and `activity_accueil.xml` with `AccueilActivity` (a tile).

## `color/` - colours that depend on the state

| File | Used for |
|---|---|
| `bottom_nav_item.xml` | client bottom bar |
| `nav_espace.xml` | lawyer and admin bottom bar (takes the theme colour) |
| `chip_bg.xml` | background of the chips (`FilterChip`) |
| `segment_text.xml` | text of the Client/Avocat switch |

## `drawable/` - backgrounds (`bg_`)

| Files | Used for |
|---|---|
| `bg_card`, `bg_card_navy` | white cards; dark "next appointment" card |
| `bg_input_card` | text fields and forms |
| `bg_avatar`, `bg_avatar_large`, `bg_circle_tint` | circles behind initials and icons |
| `bg_badge` | status badge of an appointment |
| `bg_bubble_sent`, `bg_bubble_received`, `bg_send` | chat bubbles; round button (also in the profile) |
| `bg_header_gradient`, `bg_header_gradient_card` | coloured headers: user profile; lawyer profile, booking, review |
| `bg_glass`, `bg_glass_pill`, `bg_pill_translucent` | see-through shapes on the profile header and home card |
| `bg_icon_circle`, `bg_icon_circle_red` | icons of the profile rows (red for the sensitive ones) |
| `bg_gold_soft` | rating of a review |
| `bg_segment`, `bg_segment_option`, `bg_segment_selected` | Client/Avocat switch in the registration |
| `bg_tag_chip` | not used |

## `drawable/` - icons (`ic_`)

| Files | Used for |
|---|---|
| `ic_home`, `ic_calendar`, `ic_person`, `ic_profile`, `ic_bell`, `ic_clock` | bottom bars and other screens |
| `ic_spec_affaires`, `ic_spec_famille`, `ic_spec_fiscal`, `ic_spec_immobilier`, `ic_spec_penal`, `ic_spec_travail` | speciality tiles on the home screen |
| `ic_star`, `ic_star_outline` | full and empty rating stars |
| `ic_attach`, `ic_call`, `ic_send`, `ic_videocam` | consultation |
| `ic_mail`, `ic_lock`, `ic_phone`, `ic_google` | forms |
| `ic_search`, `ic_tune`, `ic_location` | search bar and lawyer card |
| `ic_edit`, `ic_globe`, `ic_logout`, `ic_trash` | user profile |
| `ic_arrow_back`, `ic_arrow_forward`, `ic_check` | navigation and confirmation |
| `ic_launcher_background`, `ic_launcher_foreground` | the two layers of the app icon |
| `ic_chevron_right` | not used |

## Other folders

| Folder | Contains |
|---|---|
| `mipmap-*/` | the app icon, one version per screen density |
| `xml/` | `backup_rules.xml` and `data_extraction_rules.xml`: Android backup settings, unchanged from the template |
