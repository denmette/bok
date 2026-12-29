package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Html;

/**
 * UC-047 BR-001: the drawings of the public website, built from the shapes and colours of the design system: a
 * camp, a bar, a Wallet and a phone, never people.
 */
final class Drawings {

    private static final String CAMP = """
            <svg viewBox="0 0 520 400" width="520" height="400" class="bok-drawing" aria-hidden="true">
            <rect width="520" height="400" rx="28" fill="#f6ecdd"/>
            <circle class="bok-float" cx="392" cy="104" r="56" fill="#f2c14e"/>
            <g class="bok-sway"><path d="M30 60 Q260 130 490 60" fill="none" stroke="#17324d" stroke-width="2"/>
            <path d="M70 73l14 30 14-26z" fill="#b94f2c"/><path d="M130 89l14 30 14-26z" fill="#237a70"/>
            <path d="M190 99l14 30 14-26z" fill="#f2c14e"/><path d="M250 102l14 30 14-27z" fill="#b94f2c"/>
            <path d="M310 98l14 30 14-28z" fill="#237a70"/><path d="M370 88l14 30 14-28z" fill="#f2c14e"/>
            <path d="M430 74l14 28 14-30z" fill="#b94f2c"/></g>
            <path d="M0 300Q130 200 260 290T520 260V372Q520 400 492 400H28Q0 400 0 372Z" fill="#237a70"/>
            <path d="M0 340Q160 270 320 330T520 320V372Q520 400 492 400H28Q0 400 0 372Z" fill="#17324d"/>
            <path d="M120 330L200 196 280 330Z" fill="#b94f2c"/><path d="M180 330L200 270 220 330Z" fill="#fff8ee"/>
            <path d="M200 196V182" stroke="#17324d" stroke-width="3"/><path d="M200 182l18 6-18 6z" fill="#f2c14e"/>
            <path d="M394 276l14-38" stroke="#b94f2c" stroke-width="6" stroke-linecap="round"/>
            <path d="M358 262h56l-7 70h-42z" fill="#fff" stroke="#17324d" stroke-width="3" stroke-linejoin="round"/>
            <path d="M362 280h48l-5 48h-38z" fill="#fcefc9"/>
            <circle class="bok-fizz" style="animation-duration:1.8s;animation-delay:0s" cx="376" cy="300" r="3.5" fill="#fff"/><circle class="bok-fizz" style="animation-duration:2.3s;animation-delay:-0.9s" cx="392" cy="314" r="3" fill="#fff"/>
            <circle class="bok-fizz" style="animation-duration:1.5s;animation-delay:-0.4s" cx="397" cy="292" r="2.5" fill="#fff"/>
            <circle cx="364" cy="264" r="13" fill="#f2c14e" stroke="#17324d" stroke-width="3"/>
            <path d="M364 252v24M352 264h24" stroke="#17324d" stroke-width="1.5"/>
            </svg>""";

    private static final String SHIELD = """
            <svg viewBox="0 0 200 200" width="200" height="200" class="bok-drawing bok-site-shield" aria-hidden="true">
            <circle cx="100" cy="100" r="96" fill="#e3f2ef"/>
            <path d="M100 36L152 56V98C152 132 128 156 100 166 72 156 48 132 48 98V56Z" fill="#237a70"/>
            <path d="M78 100l16 16 30-32" fill="none" stroke="#fff" stroke-width="9" stroke-linecap="round"
            stroke-linejoin="round"/></svg>""";

    private static final String[] STEPS = { """
            <svg viewBox="0 0 400 240" width="400" height="240" class="bok-drawing" aria-hidden="true">
            <rect x="110" y="30" width="180" height="190" rx="14" fill="#fff" stroke="#17324d" stroke-width="3"/>
            <rect x="132" y="58" width="100" height="12" rx="6" fill="#17324d"/>
            <rect x="132" y="88" width="136" height="22" rx="6" fill="#f6ecdd" stroke="#8a7b6b" stroke-width="2"/>
            <rect x="132" y="124" width="136" height="22" rx="6" fill="#f6ecdd" stroke="#8a7b6b" stroke-width="2"/>
            <rect x="132" y="168" width="84" height="30" rx="8" fill="#b94f2c"/>
            <path class="bok-float" d="M286 150L330 70 346 80 302 160 282 168Z" fill="#f2c14e" stroke="#17324d"
            stroke-width="3" stroke-linejoin="round"/></svg>""", """
            <svg viewBox="0 0 400 240" width="400" height="240" class="bok-drawing" aria-hidden="true">
            <rect x="90" y="60" width="200" height="130" rx="12" fill="#fff" stroke="#17324d" stroke-width="3"/>
            <path d="M90 70L190 140 290 70" fill="none" stroke="#17324d" stroke-width="3"/>
            <g class="bok-float"><circle cx="292" cy="68" r="38" fill="#237a70"/>
            <path d="M274 68l12 12 22-24" fill="none" stroke="#fff" stroke-width="7" stroke-linecap="round"
            stroke-linejoin="round"/></g></svg>""", """
            <svg viewBox="0 0 400 240" width="400" height="240" class="bok-drawing" aria-hidden="true">
            <path d="M0 200Q200 150 400 200V240H0Z" fill="#237a70"/>
            <path d="M60 210L130 90 200 210Z" fill="#b94f2c"/><path d="M115 210L130 165 145 210Z" fill="#fff8ee"/>
            <rect x="232" y="40" width="130" height="150" rx="12" fill="#fff" stroke="#17324d" stroke-width="3"/>
            <path d="M252 78l8 8 14-16M252 118l8 8 14-16" fill="none" stroke="#237a70" stroke-width="5"
            stroke-linecap="round"/>
            <rect x="284" y="72" width="60" height="10" rx="5" fill="#17324d"/>
            <rect x="284" y="112" width="60" height="10" rx="5" fill="#17324d"/>
            <rect x="252" y="150" width="18" height="18" rx="4" fill="none" stroke="#8a7b6b" stroke-width="3"/>
            <rect x="284" y="154" width="44" height="10" rx="5" fill="#8a7b6b"/></svg>""", """
            <svg viewBox="0 0 400 240" width="400" height="240" class="bok-drawing" aria-hidden="true">
            <rect x="110" y="24" width="110" height="196" rx="18" fill="#17324d"/>
            <rect x="120" y="44" width="90" height="150" rx="8" fill="#fff"/>
            <rect x="130" y="58" width="50" height="8" rx="4" fill="#52677b"/>
            <rect x="130" y="74" width="70" height="16" rx="5" fill="#17324d"/>
            <rect x="130" y="150" width="70" height="30" rx="8" fill="#b94f2c"/>
            <g class="bok-float"><path d="M290 126l14-38" stroke="#b94f2c" stroke-width="6" stroke-linecap="round"/>
            <path d="M250 110h64l-8 80h-48z" fill="#fff" stroke="#17324d" stroke-width="3" stroke-linejoin="round"/>
            <path d="M255 130h54l-6 55h-42z" fill="#fcefc9"/><circle class="bok-fizz" style="animation-duration:1.8s;animation-delay:0s" cx="270" cy="155" r="3.5" fill="#fff"/>
            <circle class="bok-fizz" style="animation-duration:2.3s;animation-delay:-0.9s" cx="288" cy="170" r="3" fill="#fff"/><circle class="bok-fizz" style="animation-duration:1.5s;animation-delay:-0.4s" cx="293" cy="145" r="2.5" fill="#fff"/>
            <circle cx="254" cy="112" r="14" fill="#f2c14e" stroke="#17324d" stroke-width="3"/>
            <path d="M254 99v26M241 112h26" stroke="#17324d" stroke-width="1.5"/></g>
            <circle cx="300" cy="70" r="20" fill="#f2c14e" stroke="#17324d" stroke-width="3"/>
            <circle cx="334" cy="86" r="14" fill="#f2c14e" stroke="#17324d" stroke-width="3"/></svg>""", """
            <svg viewBox="0 0 400 240" width="400" height="240" class="bok-drawing" aria-hidden="true">
            <circle class="bok-float" cx="300" cy="190" r="60" fill="#f2c14e"/>
            <path d="M0 190H400V240H0Z" fill="#17324d"/>
            <rect x="80" y="120" width="34" height="70" rx="6" fill="#237a70"/>
            <rect x="130" y="80" width="34" height="110" rx="6" fill="#b94f2c"/>
            <rect x="180" y="140" width="34" height="50" rx="6" fill="#237a70"/>
            <path d="M66 190H230" stroke="#fff8ee" stroke-width="3"/></svg>""" };

    private Drawings() {
    }

    static Component camp() {
        return new Html(CAMP);
    }

    static Component shield() {
        return new Html(SHIELD);
    }

    /** The drawing of a step of the page "Hoe het werkt", 1 to 5. */
    static Component step(int number) {
        return new Html(STEPS[number - 1]);
    }
}
