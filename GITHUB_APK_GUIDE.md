# GitHub দিয়ে Taka Motion APK বানানোর নিয়ম

এই প্রজেক্টে `.github/workflows/build-apk.yml` যুক্ত করা হয়েছে, যাতে GitHub Actions দিয়ে স্বয়ংক্রিয়ভাবে Android APK তৈরি করা যায়।

## ধাপ ১: কোড GitHub-এ পুশ করুন
AI Studio-এর মেনু থেকে **Push to GitHub** (অথবা ZIP ডাউনলোড করে GitHub repository-তে আপলোড) করে কোড `main` ব্রাঞ্চে পুশ করুন।

## ধাপ ২: APK ডাউনলোড করুন
1. আপনার GitHub repository খুলে উপরের **Actions** ট্যাবে যান।
2. বাম পাশে **Build Taka Motion APK** সিলেক্ট করুন।
   - `main` ব্রাঞ্চে পুশ করলে বিল্ড অটোমেটিক শুরু হবে।
   - নিজে যেকোনো সময় চালাতে চাইলে **Run workflow** বাটনে ক্লিক করুন (Debug / Release / Both বেছে নিতে পারবেন)।
3. বিল্ড শেষ হলে (সবুজ টিক চিহ্ন এলে) সেই রান-এ ক্লিক করে নিচের **Artifacts** সেকশন থেকে **TakaMotion-APK** ডাউনলোড করে আনজিপ করুন।
4. ফোনে `TakaMotion-debug.apk` (বা `TakaMotion-release.apk`) ইনস্টল করুন।

> **সরাসরি ডাউনলোড (আনজিপ ছাড়া):** **Run workflow** চালানোর সময় `Also publish APK to GitHub Releases` টিক দিন অথবা `v1.0` ট্যাগ পুশ করুন—তাহলে সরাসরি **Releases** পেজ থেকে APK ডাউনলোড করা যাবে।

## (ঐচ্ছিক) Play Store-এর জন্য নিজস্ব Release Keystore ব্যবহার করতে চাইলে
GitHub Repository → **Settings → Secrets and variables → Actions → New repository secret**-এ এই ৩টি Secret যোগ করুন (alias অবশ্যই `upload` হতে হবে):
- `KEYSTORE_BASE64`: আপনার `.jks` ফাইলের Base64 টেক্সট (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password
