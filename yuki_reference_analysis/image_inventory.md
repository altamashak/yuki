# Image & Visual Asset Inventory

## 1. User-Provided Reference Assets
| Source Path | Description | Usage in YUKI | Licensing Note |
|---|---|---|---|
| `/public/assets/aistudio/image_6065c7f5.png` | Rounded purple-lavender square (`#C77DFF` -> `#9B6BFF`) with glossy yellow cat (`#FFC93C`), heart nose, and pink paw | Cropped into `app/src/main/res/drawable/yuki_cat_logo.png` (392x392 RGBA), adaptive foreground/background (`ic_launcher_foreground.xml`, `ic_launcher_background.xml` `#B478F5`), and legacy/round mipmaps (`mdpi`–`xxxhdpi`), plus A1 Sign-In, A2 Complete Profile, and About YUKI branding | **Decision D4 caveat:** Owner must confirm commercial ownership/licensing rights to this cat artwork prior to production Play Store release |
| `/public/assets/aistudio/image_4327f9b8.png` | YUKI Sign-In screen visual reference (white/cool `#FAFAFF` canvas, top-right `Help`, centered cat icon, `"Yuki"`, `"Connect • Chat • Have Fun"`, pill `"Sign in with Google"` w/ G emblem & vertical divider, violet underlined `Terms of Service` & `Privacy Policy`) | Directly replicated in `AuthScreen.kt` (A1) | Reference design screenshot |

## 2. Existing Vector & Generated Assets
- **Icons:** Material Icons Extended (`material-icons-extended`) Rounded/Filled/Outlined variants; custom `Canvas` Google `"G"` multi-color mark on `AuthScreen` and decorative 18% opacity lavender pawprints on `CompleteProfileScreen`.
- **WebP Cleanup:** Removed template `mipmap-*/ic_launcher*.webp` artifacts to avoid duplicate resource collisions with generated PNG adaptive/round icons.
