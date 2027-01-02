const formulari = document.getElementById("formulari-perditesimit");
const butoni = document.getElementById("ruaj-ndryshimet");
const mesazhi = document.getElementById("mesazhi");

const csrfToken = document.querySelector('meta[name="_csrf"]').content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

formulari.addEventListener("submit", async (event) => {
    event.preventDefault();

    const libri = {
        titulli: document.getElementById("titulli").value.trim(),
        permbledhja: document.getElementById("permbledhja").value.trim(),
        gjuha: document.getElementById("gjuha").value.trim()
    };

    if (!libri.titulli || !libri.gjuha) {
        mesazhi.setAttribute("role", "alert");
        mesazhi.textContent = "Plotëso titullin dhe gjuhën.";
        return;
    }

    butoni.disabled = true;
    butoni.textContent = "Duke ruajtur…";

    mesazhi.setAttribute("role", "status");
    mesazhi.textContent = "Po ruhen ndryshimet.";

    try {
        const pergjigjja = await fetch(formulari.action, {
            method: "PUT",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrfHeader]: csrfToken
            },
            body: JSON.stringify(libri)
        });

        if (pergjigjja.redirected || pergjigjja.status === 401) {
            throw new Error("Hyr përsëri në llogari për të vazhduar.");
        }

        if (pergjigjja.status === 400) {
            throw new Error(
                "Kontrollo plotësimin dhe gjatësinë e fushave."
            );
        }

        if (pergjigjja.status === 403) {
            throw new Error(
                "Përditësimi nuk u lejua. Rifresko faqen dhe " +
                "sigurohu që je kyçur si bibliotekar."
            );
        }

        if (pergjigjja.status === 404) {
            throw new Error("Libri nuk ekziston më.");
        }

        if (!pergjigjja.ok) {
            throw new Error(
                "Ndryshimet nuk u ruajtën. Provo përsëri më vonë."
            );
        }

        const libriIRuajtur = await pergjigjja.json();

        mesazhi.textContent =
            `Libri "${libriIRuajtur.titulli}" u përditësua me sukses.`;
    } catch (gabimi) {
        mesazhi.setAttribute("role", "alert");

        mesazhi.textContent = gabimi instanceof TypeError
            ? "Ruajtja nuk u konfirmua. Kontrollo lidhjen dhe katalogun."
            : gabimi.message;
    } finally {
        butoni.disabled = false;
        butoni.textContent = "Ruaj ndryshimet";
    }
});

butoni.disabled = false;