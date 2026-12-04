(() => {
    const butonat = document.querySelectorAll(".dorezo-librin");
    const mesazhi = document.getElementById("mesazhi-dorezimit");

    const csrfToken = document.querySelector('meta[name="_csrf"]').content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

    butonat.forEach((butoni) => {
        butoni.addEventListener("click", async () => {
            const rezervimiId = Number(butoni.dataset.rezervimiId);
            let uDorezua = false;

            butoni.disabled = true;
            butoni.textContent = "Duke regjistruar…";

            document.getElementById("mesazhi-miratimit").textContent = "";
            mesazhi.setAttribute("role", "status");
            mesazhi.textContent = "Po regjistrohet marrja e librit.";

            try {
                const pergjigjja = await fetch(
                    `/api/huazimet/nga-rezervimi/${rezervimiId}`,
                    {
                        method: "POST",
                        credentials: "same-origin",
                        headers: {
                            "Accept": "application/json",
                            [csrfHeader]: csrfToken
                        }
                    }
                );

                if (pergjigjja.redirected || pergjigjja.status === 401) {
                    throw new Error("Hyr përsëri në llogari për të vazhduar.");
                }

                if (pergjigjja.status === 403) {
                    throw new Error(
                        "Veprimi nuk u lejua. Rifresko faqen dhe " +
                        "sigurohu që je kyçur si bibliotekar."
                    );
                }

                if (pergjigjja.status === 404) {
                    throw new Error("Rezervimi nuk u gjet. Rifresko listën.");
                }

                if (pergjigjja.status === 409) {
                    throw new Error(
                        "Dorëzimi nuk u lejua. Kontrollo rezervimin, " +
                        "abonimin dhe gjendjen e kopjes."
                    );
                }

                if (!pergjigjja.ok) {
                    throw new Error(
                        "Nuk u konfirmua rezultati. Rifresko listën për ta kontrolluar."
                    );
                }

                const huazimi = await pergjigjja.json();
                uDorezua = true;

                const rreshti = butoni.closest("tr");
                const statusi = rreshti.querySelector(".statusi");

                statusi.textContent = "PERFUNDUAR";
                statusi.dataset.status = "PERFUNDUAR";

                const afati = new Date(
                    huazimi.afatiKthimit
                ).toLocaleString("sq-AL");

                mesazhi.textContent =
                    "Libri u dorëzua. Afati i kthimit: " + afati + ".";
            } catch (gabimi) {
                mesazhi.setAttribute("role", "alert");

                mesazhi.textContent = uDorezua
                    ? "Dorëzimi u regjistrua. Rifresko faqen për të parë rezultatin."
                    : gabimi instanceof TypeError || gabimi instanceof SyntaxError
                        ? "Nuk u konfirmua rezultati. Rifresko listën për ta kontrolluar."
                        : gabimi.message;
            } finally {
                butoni.disabled = uDorezua;
                butoni.textContent = uDorezua ? "U dorëzua" : "Dorëzo librin";
            }
        });

        butoni.disabled = false;
    });
})();