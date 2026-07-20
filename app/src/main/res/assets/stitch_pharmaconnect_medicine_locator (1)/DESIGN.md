---
name: Clinical Clarity
colors:
  surface: '#f9f9ff'
  surface-dim: '#d3daea'
  surface-bright: '#f9f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f0f3ff'
  surface-container: '#e7eefe'
  surface-container-high: '#e2e8f8'
  surface-container-highest: '#dce2f3'
  on-surface: '#151c27'
  on-surface-variant: '#424752'
  inverse-surface: '#2a313d'
  inverse-on-surface: '#ebf1ff'
  outline: '#727783'
  outline-variant: '#c2c6d4'
  surface-tint: '#005db6'
  primary: '#00478d'
  on-primary: '#ffffff'
  primary-container: '#005eb8'
  on-primary-container: '#c8daff'
  inverse-primary: '#a9c7ff'
  secondary: '#006d33'
  on-secondary: '#ffffff'
  secondary-container: '#75f999'
  on-secondary-container: '#007236'
  tertiary: '#793100'
  on-tertiary: '#ffffff'
  tertiary-container: '#9f4300'
  on-tertiary-container: '#ffcfb9'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#d6e3ff'
  primary-fixed-dim: '#a9c7ff'
  on-primary-fixed: '#001b3d'
  on-primary-fixed-variant: '#00468c'
  secondary-fixed: '#78fc9c'
  secondary-fixed-dim: '#5adf82'
  on-secondary-fixed: '#00210b'
  on-secondary-fixed-variant: '#005225'
  tertiary-fixed: '#ffdbcb'
  tertiary-fixed-dim: '#ffb691'
  on-tertiary-fixed: '#341100'
  on-tertiary-fixed-variant: '#793100'
  background: '#f9f9ff'
  on-background: '#151c27'
  surface-variant: '#dce2f3'
  medical-blue-light: '#E6F0F8'
  healthcare-green-light: '#EBF6EF'
  alert-gold: '#F59E0B'
  background-soft: '#F9FAFB'
  surface-border: '#E5E7EB'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '700'
    lineHeight: 56px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 40px
    letterSpacing: -0.01em
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
  title-lg:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-sm:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.05em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 4px
  xs: 8px
  sm: 16px
  md: 24px
  lg: 40px
  xl: 64px
  gutter: 24px
  margin-mobile: 16px
  max-width-desktop: 1280px
---

## Brand & Style
The design system is rooted in the "Clinical Clarity" ethos—a design direction that prioritizes trust, precision, and accessibility. It targets healthcare professionals, pharmacists, and patients who require a high-functioning interface that minimizes cognitive load during critical tasks.

The style is **Corporate / Modern** with a lean towards **Minimalism**. It utilizes expansive white space to denote cleanliness and a structured information hierarchy to convey reliability. Visual elements are intentional, avoiding decorative "noise" in favor of clear, legible, and actionable data displays.

## Colors
The palette is anchored by "Medical Blue" (#005EB8), a color synonymous with stability and authority in the healthcare sector. "Healthcare Green" (#00A651) is used strategically for growth, wellness, and positive confirmations. 

To maintain a clinical and sterile feel, the design system utilizes a high proportion of white (`#FFFFFF`) and "Background Soft" (`#F9FAFB`) for large surfaces. "Alert Gold" is reserved specifically for warnings, pending statuses, or critical attention items. All color combinations must meet WCAG AA contrast standards to ensure accessibility for users with visual impairments.

## Typography
Inter is selected for its exceptional legibility and neutral, systematic character. The type scale is built on a 4px baseline grid to ensure vertical rhythm. 

Headlines use semi-bold weights with slight negative letter spacing to feel modern and "tight." Body text remains at a standard weight with generous line-height to ensure comfortable reading of medical reports and drug information. Labels are set in medium weights with increased letter spacing for clarity in compact UI areas like status chips or table headers.

## Layout & Spacing
The layout follows a **Fluid Grid** model with fixed maximum widths for desktop to maintain readability. 
- **Desktop (1024px+):** 12-column grid, 24px gutters, 40px+ page margins.
- **Tablet (768px - 1023px):** 8-column grid, 20px gutters, 24px page margins.
- **Mobile (<767px):** 4-column grid, 16px gutters, 16px page margins.

Spacing follows a strict 8px increment rule (except for the 4px "base" unit for fine-tuning micro-components). Larger spacing increments (40px, 64px) are used to separate distinct sections of a page, creating a "breathable" clinical environment.

## Elevation & Depth
Elevation in this design system is communicated through **Tonal Layers** and **Ambient Shadows**. Surfaces are primarily flat, using subtle background shifts (from white to light gray) to indicate hierarchy.

Shadows are used sparingly to signify interactivity or temporary overlays. They are extra-diffused with low opacity (e.g., `0, 0, 0, 0.05`) and often tinted with a hint of Medical Blue to keep the shadows from feeling "dirty." High-elevation elements (like modals) use a soft blur to separate the foreground from the background, while low-elevation elements (like cards) use a 1px border combined with a very soft shadow.

## Shapes
The shape language is defined by "Rounded" (8px/0.5rem) corners. This radius is applied to buttons, input fields, and cards. It strikes a balance between the rigid "sharp" corners of legacy medical software and the overly "bubbly" feel of consumer apps. Large containers like modals or hero banners may use `rounded-xl` (24px) to feel more inviting.

## Components
- **Buttons:** Primary buttons use the Medical Blue background with white text. Success actions use Healthcare Green. Buttons feature a minimum height of 48px to ensure they are touch-friendly.
- **Inputs:** Text fields use a 1px `surface-border` and a white background. On focus, the border shifts to Medical Blue with a subtle outer glow.
- **Cards:** Cards are the primary container for information. They feature a white background, an 8px corner radius, and a 1px light gray border.
- **Chips/Badges:** Used for status indication (e.g., "Active", "Pending"). These use a low-saturation background version of the status color (e.g., `healthcare-green-light`) with high-contrast text.
- **Alerts:** Top-level banners for critical info use the Alert Gold as a left-border accent to grab attention without overwhelming the user.
- **Data Tables:** Highly structured with 1px horizontal dividers and "Medical Blue" header text. Row hover states use `background-soft`.