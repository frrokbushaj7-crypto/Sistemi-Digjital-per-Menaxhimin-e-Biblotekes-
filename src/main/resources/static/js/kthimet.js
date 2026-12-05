(() => {
    const butonat = document.querySelectorAll(".kthe-librin");
    const mesazhi = document.getElementById("mesazhi-kthimit");

    const csrfToken = document.querySelector(
        'meta[name="_csrf"]'
    ).content;

    const csrfHeader = document.querySelector(
        'meta[name="_csrf_header"]'
    ).content;

    butonat.forEach((butoni) => {
        butoni.addEventListener("click", async () => {
            const huazimiId = Number(butoni.dataset.huazimiId);
            let uKthye = false;

            butoni.disabled = true;
            butoni.textContent = "Duke regjistruar…";

            mesazhi.setAttribute("role", "status");
            mesazhi.textContent = "Po regjistrohet kthimi i librit.";

            try {
                const pergjigjja = await fetch(
                    `/api/huazimet/${huazimiId}/kthe`,
                    {
                        method: "POST",
                        credentials: "same-origin",
                        headers: {
                            Accept: "application/json",
                            [csrfHeader]: csrfToken
                        }
                    }
                );

                if (pergjigjja.redirected || pergjigjja.status === 401) {
                    throw new Error("Hyr përsëri në llogari.");
                }

                if (pergjigjja.status === 403) {
                    throw new Error(
                        "Veprimi nuk u lejua. Rifresko faqen dhe kontrollo që je kyçur si bibliotekar."
                    );
                }

                if (pergjigjja.status === 404) {
                    throw new Error(
                        "Huazimi nuk u gjet. Rifresko listën."
                    );
                }

                if (pergjigjja.status === 409) {
                    throw new Error(
                        "Kthimi nuk u lejua. Kontrollo huazimin dhe gjendjen e kopjes."
                    );
                }

                if (!pergjigjja.ok) {
                    throw new Error(
                        "Nuk u konfirmua rezultati. Rifresko listën për ta kontrolluar."
                    );
                }

                uKthye = true;

                const huazimi = await pergjigjja.json();
                const rreshti = butoni.closest("tr");

                rreshti.querySelector(".data-kthimit").textContent =
                    new Date(huazimi.dataKthimit).toLocaleString("sq-AL");

                const statusi = rreshti.querySelector(".statusi");
                statusi.textContent = "I kthyer";
                statusi.dataset.status = "KTHYER";

                mesazhi.textContent = "Kthimi i librit u regjistrua me sukses.";
            }
            catch (gabimi) {
                mesazhi.setAttribute("role", "alert");

                mesazhi.textContent = uKthye
                    ? "Kthimi u regjistrua. Rifresko faqen për të parë rezultatin."
                    : gabimi instanceof TypeError || gabimi instanceof SyntaxError
                        ? "Nuk u konfirmua rezultati. Rifresko listën për ta kontrolluar."
                        : gabimi.message;
            }
            finally {
                butoni.disabled = uKthye;
                butoni.textContent = uKthye
                    ? "U kthye"
                    : "Regjistro kthimin";
            }
        });

        butoni.disabled = false;
    });
})();