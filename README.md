<div align="center">

<img src="app/src/main/res/drawable-nodpi/ron1n_mark.png" width="96" alt="">

# ron1n tv

**Film, serie, TV in diretta e sport in un'unica app per Fire TV, Android TV e Google TV, tutta in italiano.**

[![Release](https://img.shields.io/github/v/release/1r0n51uv/ron1n-tv?include_prereleases&label=release&style=for-the-badge)](https://github.com/1r0n51uv/ron1n-tv/releases)
[![Licenza](https://img.shields.io/badge/licenza-GPL--3.0-blue?style=for-the-badge)](LICENSE)
[![Basata su Nuvio + IPTV](https://img.shields.io/badge/basata%20su-Nuvio%20%2B%20IPTV-8A2BE2?style=for-the-badge)](https://github.com/homelessbrian/NuvioPlusIPTV)

</div>

---

ron1n tv è un fork personale di [Nuvio + IPTV](https://github.com/homelessbrian/NuvioPlusIPTV), che a sua volta si basa su [NuvioTV](https://github.com/NuvioMedia/NuvioTV). Tiene il motore e il player di Nuvio e li adatta all'uso di tutti i giorni in Italia: lingua e cataloghi italiani, una Home pensata per quello che si guarda davvero, e solo le funzioni che servono.

Il fork segue gli aggiornamenti di Nuvio + IPTV: le novità di upstream vengono unite nel ramo `ron1n-tv`.

## Cosa c'è

- **Tutto in italiano**: interfaccia, Calendario, Sport e nomi dei cataloghi. Restano solo italiano e inglese.
- **Cataloghi italiani**: l'addon TMDB configurato in it-IT viene aggiunto e messo primo al primo avvio.
- **Home ordinata**: Continua a guardare, In arrivo, Preferiti, Canali preferiti, poi i cataloghi.
- **In arrivo**: le prossime puntate delle serie seguite, i programmi della guida TV (con il badge LIVE quando sono in onda, e OK apre il canale) e le partite delle squadre preferite della settimana.
- **Film e Serie**: due pagine con lo stesso aspetto della Home, filtrate per tipo.
- **Trailer** in alto a destra quando ci si ferma su un titolo.
- **Barra laterale** nera sfumata, con logo e nome, che non cambia sezione da sola.
- **Indietro non chiude mai l'app**: riporta alla Home, e riaprendo si torna dov'eri.
- **Impostazioni rapide** come prima voce, con le fonti torrent da attivare o spegnere.
- **Player completo**: salta intro, riepilogo e titoli di coda, episodio successivo in automatico con la stessa fonte e precaricato, sottotitoli OpenSubtitles anche per i titoli TMDB.
- **TV in diretta, Sport e Calendario** di Nuvio + IPTV, con lo Sport limitato al calcio europeo.
- Addon e plugin, P2P, accesso all'account Nuvio con QR, VPN integrata, aggiornamenti dall'app.

## Cosa è stato tolto

Debrid, Usenet, profili multipli, Trakt e Simkl, watch party, lingue diverse da italiano e inglese, Sentry. La build è solo per `armeabi-v7a`.

## Installazione

Scarica l'APK dall'ultima [release](https://github.com/1r0n51uv/ron1n-tv/releases) e installalo sulla TV, ad esempio con `adb install`.

## Compilare

```sh
tools/gradle.sh :app:assembleFullDebug
```

Le chiavi (Supabase, TMDB, IntroDB e simili) vanno in `local.properties`, che non è nel repository.

## Crediti

Tutto il lavoro di base è di [NuvioMedia](https://github.com/NuvioMedia/NuvioTV) e di [homelessbrian](https://github.com/homelessbrian/NuvioPlusIPTV) con i suoi collaboratori (VPN, Multiview e portali Stalker di [ghbarker](https://github.com/ghbarker)). Dati sportivi da ESPN e TheSportsDB, palinsesti da TVmaze, immagini da TMDB, rilevamento pubblicità con [Comskip](https://github.com/erikkaashoek/Comskip). ron1n tv non è affiliata a nessuno di loro.

## Note legali

L'app è un player lato client: non ospita né distribuisce contenuti e non include canali, playlist o fonti. Usa solo fonti che possiedi o a cui hai diritto di accedere.

Distribuita con licenza **GNU General Public License v3.0**, come Nuvio. Vedi [LICENSE](LICENSE).
