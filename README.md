# MosqueFinder (`com.abswer.mosquefinder`)

আহলে সুন্নাত ওয়াল জামাতের যাচাইকৃত মসজিদ, জামাতের সময়সূচি, অফলাইন জেলা প্যাক ও কমিউনিটি অবদানের জন্য তৈরি অ্যান্ড্রয়েড অ্যাপ (Jetpack Compose + Material 3 + MapLibre + Firebase Spark Stack)।

## ছবি স্টোরেজ আর্কিটেকচার (Firebase Storage ছাড়াই — পদ্ধতি ক)

1. **পেন্ডিং সাবমিশন**: ইউজার ছবি পাঠালে [ImageCompressor](app/src/main/kotlin/com/abswer/mosquefinder/util/ImageCompressor.kt)-এ WebP (`≤ 50 KB`) হয়ে অস্থায়ীভাবে Firestore `submissionPhotos/{submissionId}` কালেকশনে যায়।
2. **অ্যাডমিন অনুমোদন -> GitHub (+ GitLab) অটো-পুশ**: অ্যাডমিনের ডিভাইসে এনক্রিপ্ট করা Fine-Grained PAT দিয়ে ([AdminMediaHostStore](app/src/main/kotlin/com/abswer/mosquefinder/data/local/AdminMediaHostStore.kt) ও [ExternalPhotoHostClient](app/src/main/kotlin/com/abswer/mosquefinder/data/remote/ExternalPhotoHostClient.kt)) অনুমোদিত ছবি সরাসরি এই রিপোজিটরির [`photos/`](photos/README.md) ফোল্ডারে (`photos/<mosqueId>.webp`) আপলোড হয়, Firestore-এ ইমিউটেবল `photoUrl` সংরক্ষণ করে এবং অস্থায়ী `submissionPhotos` ডকুমেন্ট মুছে দেয়।
3. **GitLab অটো-মিরর**:
   - অ্যাপের **অ্যাডমিন প্যানেল -> মিডিয়া ও ব্যাকআপ** থেকে সরাসরি GitLab Token দিলেও একসাথে GitLab-এ পুশ হবে, **অথবা**
   - GitHub রিপোজিটরির `Settings -> Secrets and variables -> Actions`-এ `GITLAB_MIRROR_TOKEN` (এবং চাইলে `GITLAB_MIRROR_REPO`, ডিফল্ট `appsabswer/MosqueFinder`) যুক্ত করলে [photo-storage-and-mirror.yml](.github/workflows/photo-storage-and-mirror.yml) প্রতিটি আপলোডের পর স্বয়ংক্রিয়ভাবে GitLab-এ মিরর করে দেবে।
4. **অ্যাপে অটো-শো**: মসজিদের বিস্তারিত স্ক্রিন খুললেই `photoUrl` (jsDelivr CDN -> `photoMirrorUrl` -> `raw.githubusercontent.com`) থেকে ছবি অটোমেটিক ডাউনলোড হয়ে ডিভাইসের লোকাল ক্যাশে সংরক্ষিত হয়।

## বিল্ড ও ইউনিট টেস্ট

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```
