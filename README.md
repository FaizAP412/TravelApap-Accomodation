## Load Testing Results - Tugas Kelompok

Berikut adalah hasil screenshot dari load testing yang telah dilakukan:

#### Load Testing Screenshots
![Screenshot 1](assets/Screenshot%202025-12-01%20at%2004.00.39.png)
![Screenshot 2](assets/Screenshot%202025-12-01%20at%2004.00.47.png)
![Screenshot 3](assets/Screenshot%202025-12-01%20at%2004.01.03.png)
![Screenshot 4](assets/Screenshot%202025-12-01%20at%2004.05.58.png)

---

## Swagger API Documentation

API Documentation dapat diakses melalui Swagger UI:

- **Local Development:** [http://localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html)
- **Production:** [https://api.2306221352.site/swagger-ui/index.html](https://api.2306221352.site/swagger-ui/index.html)

#### Swagger UI Screenshot
![Swagger UI](assets/swagger-screenshot.png)

### Available API Endpoints

| Category | Endpoints |
|----------|-----------|
| **Auth** | `/api/auth/me`, `/api/auth/validate` |
| **Property** | `/api/property`, `/api/property/create`, `/api/property/update`, `/api/property/delete` |
| **Bookings** | `/api/bookings`, `/api/bookings/create`, `/api/bookings/update`, `/api/bookings/status` |
| **Support Tickets** | `/api/support-tickets`, `/api/support-tickets/{id}/messages`, `/api/support-tickets/{id}/progress` |
| **Reviews** | `/api/accommodation-reviews` |

---

1. ### Masukan bukti screenshot bahwa kalian sudah berhasil melakukan deploy Sidating BE1, BE2 dan FE, serta BE dan FE Tugas Individu. Untuk sidating, masukan screenshot seperti bagian pada Test-BE1, Test-BE2 dn Test-FE di halaman 39. Untuk TI masukan screenshot untuk BE tampilkan salah satu request (bebas yang mana saja) pada bruno/postman menghasilkan response yang valid, pastikan juga url nya ada pada screenshot dan untuk FE tampilkan screenshot halaman sudah dapat diakses dengan url hasil deployment, pastikan url nya juga ada pada screenshot.

#### Test BE-1
![Preview Test](assets/TestLoginBE1.png)
![Preview Test](assets/TestPostBE1.png)
![Preview Test](assets/TestCrossBE1.png)

#### Test BE-2
![Preview Test](assets/TestLoginBE2.png)
![Preview Test](assets/TestProfileBE2.png)
![Preview Test](assets/TestCrossBE2.png)

#### Test FE-Sidating
![Preview Test](assets/TestFE-Sidating.png)

#### Test TI
![Preview Test](assets/TestFE-TI.png)
![Preview Test](assets/TestBE-TI.png)

2. ### Buatlah gambar pipeline CI/CD kalian sendiri, sesuai dengan yang kalian lakukan pada deployment Tugas Individunya (buatkan untuk Spring Boot saja), dan berikan deskripsi singkatnya !
#### Ilustrasi Pipeline
![Preview Pipeline](assets/PipelineCICD.png)

Pipeline CI/CD ini terdiri dari tiga tahapan (stages) utama untuk men-deploy aplikasi Spring Boot ke Kubernetes:

- Build: Mengcompile kode Java menggunakan Gradle untuk menghasilkan file .jar (artifact). Pada tahap ini saya memastikan untuk tidak mengambil file plain.jar.

- Docker Push: Membuat Docker Image dari file .jar tersebut, lalu meng-push image tersebut ke Docker Hub dengan tag spesifik (SHA Commit).

- Deploy: Masuk ke server EC2 via SSH, membuat file konfigurasi (configmap.yaml, secret.yaml, deployment.yaml), lalu melakukan apply ke Kubernetes Cluster menggunakan kubectl.

3. ### Buatlah gambar pipeline CI/CD Improvement, yang menggambarkan pipeline yang lebih complete dan terstruktur dibandingkan pipeline yang sekarang kalian terapkan (jika kalian bisa melakukan perbaikan apa yang akan kalian tambahkan/perbaiki dari pipeline yang telah digunakan sebelumnya), berikan juga penjelasan singkat terkait improvement yang kalian lakukan!
#### Ilustrasi Pipeline
![Preview Pipeline](assets/PipelineCICDImprove.png)

Improvement yang dilakukan antara lain:
- Penambahan Stage Test & Quality: Untuk mencegah kode yang memiliki bug logika atau celah keamanan masuk ke tahap build. Jika kode yang dibuat kurang baik atau test gagal, pipeline akan otomatis berhenti sebelum membuang resource untuk mem-build Docker Image.

- Pemisahan Environment antara Staging & Production: Agar developer bisa memastikan konfigurasi Kubernetes dan aplikasi berjalan lancar di lingkungan yang mirip aslinya tanpa mengganggu pengguna asli. Jika deployment di Staging sukses, baru dilanjutkan ke Production.

- Manual Approval: Memberikan kontrol kepada Lead Developer untuk memvalidasi hasil di Staging sebelum menyetujui perilisan ke server Production. Ini mencegah deployment yang tidak sengaja atau prematur.

4. ### Pada EC2 instance yang kalian gunakan, kalian diperintahkan untuk mengaitkan dengan Elastic IP. Mengapa demikian ? Lalu apa yang terjadi jika kalian tidak mengaitkan instance dengan Elastic IP ?

Elastic IP di AWS memberikan alamat IP Publik Statis (Tetap). Secara default, jika instance EC2 dimatikan (Stop) dan dinyalakan lagi (Start), IP Publik-nya akan berubah. Jika IP berubah maka konfigurasi DNS (Domain ke IP) akan putus dan harus diedit manual. Selain itu, konfigurasi SSH di GitLab CI/CD (EC2_HOST) akan gagal terkoneksi dan harus diupdate setiap kali server restart.

5. ### Apa perbedaan utama dari penggunaan Docker dan Kubernetes pada praktikum ini ?

Docker: Digunakan sebagai Packaging Tool. Fungsinya untuk membungkus aplikasi Java (JAR) beserta environment-nya (JDK) menjadi satu unit portable bernama "Image".

Kubernetes: Digunakan sebagai Orchestration Tool. Fungsinya menjalankan, mengelola, dan menjaga agar container dari Image Docker running di dalam server. Kubernetes yang mengatur replika, networking, dan scaling.

6. Dari keseluruhan pipeline yang dibuat, menurutmu proses mana yang paling penting dan mengapa ?

Menurut saya, proses Deploy (khususnya Management Configuration) adalah yang paling krusial dan tricky. Mengapa? Berdasarkan pengalaman saya, meskipun build sukses dan image berhasil dibuat, aplikasi tetap bisa gagal total (CrashLoopBackOff) jika konfigurasi Environment Variables (ConfigMap/Secret) tidak sinkron dengan apa yang diminta oleh Deployment. Proses menyambungkan credentials ke dalam cluster adalah kunci agar aplikasi bisa berjalan.

7. ### Pada konfigurasi kubernetes, sebenarnya kalian menggunakan 5 file konfigurasi 3 pada repository folder k8s dan 2 (secret.yaml & config.yaml) dibuat pada .gitlab-ci.yml. Buatkan penjelasan kegunaan dari kelima file tersebut !

- deployment.yaml : Merupakan konfigurasi utama untuk mengelola lifecycle aplikasi di dalam cluster. File ini mendefinisikan spesifikasi container (seperti Image Docker dan versi tag yang digunakan), menentukan jumlah replika (Pod) untuk menjamin ketersediaan aplikasi, serta memetakan variabel lingkungan (environment variables) yang diambil dari ConfigMap dan Secret ke dalam container.

- service.yaml : Berfungsi sebagai abstraksi jaringan yang menyediakan alamat IP dan port yang stabil untuk sekumpulan Pod. File ini memungkinkan komunikasi antar komponen di dalam cluster (internal networking) dengan meneruskan lalu lintas data menuju Pod yang aktif, terlepas dari perubahan IP dinamis yang terjadi pada Pod tersebut.

- ingress.yaml : Mengelola akses eksternal ke layanan-layanan (Services) di dalam cluster, biasanya melalui protokol HTTP atau HTTPS. File ini berisi aturan routing yang memetakan permintaan dari domain publik (misalnya 2306221352.site) ke Service backend yang sesuai, serta menangani terminasi SSL/TLS.

- configmap.yaml : Objek API yang digunakan untuk menyimpan data konfigurasi non-sensitif dalam format key-value pairs. File ini memisahkan konfigurasi lingkungan (seperti DATABASE_URL_PROD atau nama pengguna) dari container image, sehingga aplikasi menjadi portabel dan mudah dikonfigurasi ulang tanpa perlu membangun ulang image.

- secret.yaml : Objek yang dirancang khusus untuk menyimpan data sensitif, seperti password, token API, atau JWT Secret Key. Berbeda dengan ConfigMap, data di dalam Secret disimpan dalam format terenkripsi atau Base64 encoded untuk meminimalkan risiko eksposur informasi rahasia di dalam sistem.

8. ### Tanpa kalian sadari konfigurasi yang sudah kalian lakukan baik untuk docker database maupun deployment kubernetes sudah menerapkan start on restart, padahal by default docker dan kubernetes tidak menerapkan ini (jika server dimatikan lalu dinyalakan ulang service tetap mati dan harus dinyalakan ulang). Jelaskan dibagian mana sistem start on restart ini kalian terapkan dan bagaimana diterapkannya ?

Docker biasanya diterapkan dengan flag `--restart always` atau `restart: always` di docker-compose. Ini memaksa daemon Docker menyalakan ulang container jika server reboot.

Kubernetes sudah bawaan memiliki fitur Start on Restart dari Kubernetes melalui objek Deployment dan ReplicaSet. Di file `deployment.yaml`, kita mendefinisikan replicas: 1. Kubernetes Controller Manager akan terus memantau; jika node restart dan pod mati, Kubernetes mendeteksi jumlah pod jadi 0, padahal targetnya 1, sehingga ia otomatis menjadwalkan pembentukan pod baru (Self-Healing).


9. ### Apa keuntungan dari menerapkan kubernetes pada proses deployment kalian, dibandingkan langsung run image docker saja di server ?

- Zero Downtime Deployment: Kubernetes bisa melakukan Rolling Update (membuat pod baru versi baru, memastikan nyala, baru mematikan pod lama). Docker run biasa harus matikan lama -> nyalakan baru (ada jeda mati).

- Self-Healing: Jika aplikasi crash, Kubernetes otomatis restart pod-nya.

- Configuration Management: Pemisahan jelas antara konfigurasi (ConfigMap/Secret) dan aplikasi.

- Scalability: Mudah menaikkan jumlah instance (replika) hanya dengan satu perintah.

10. Jelaskan perbedaan antara ketiga tipe service dari kubernetes, yaitu ClusterIP, NodePort dan LoadBalancer ? Dan kira-kira mengapa menggunakan ClusterIP merupakan pilihan yang sesuai untuk praktikum ini ?

- ClusterIP: Hanya memberi IP internal yang hanya bisa diakses dari DALAM cluster.

- NodePort: Membuka port fisik di server (misal port 30000) agar bisa diakses langsung via IP Server.

- LoadBalancer: Meminta penyedia cloud (AWS) menyediakan Load Balancer fisik (berbayar).

Karena pada praktikum menggunakan Ingress Controller (Traefik/Nginx). Ingress berfungsi sebagai Reverse Proxy yang menerima traffic dari luar, lalu meneruskannya ke Service via ClusterIP. Cara ini lebih aman karena tidak membuka banyak port dan hemat biaya karena tidak perlu sewa Load Balancer AWS.

11. Apa pelajaran terpenting yang kamu dapatkan dari proses deployment otomatis ini, dan bagaimana konsep CI/CD bisa diterapkan pada proyek lain?

Pentingnya konsistensi nama variabel (seperti kasus DATABASE_URL_PROD vs _2) dan pemahaman struktur build (masalah plain.jar). CI/CD membuat pekerjaan lebih mudah karena proses deployment berjalan otomatis, tapi debug-nya membutuhkan pemahaman mendalam tentang bagaimana setiap komponen yang terlibat (GitLab -> Docker -> K8s) bekerja. Memahami dimana kesalahannya berada menjadi kunci untuk mempermudah debug. CI/CD bisa diterapkan pada proyek Mobile Apps (Build .apk otomatis dan upload ke PlayStore) yang tujuannya mengurangi human error dalam proses yang berulang.

