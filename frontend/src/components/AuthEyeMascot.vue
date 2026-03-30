<template>
  <div ref="containerRef" class="mascot-wrapper" aria-hidden="true">
    <svg
      class="mascot-svg"
      :class="`mood-${mood}`"
      viewBox="0 0 760 460"
      preserveAspectRatio="xMidYMid slice"
      @mousemove="onPointerMove"
      @touchmove.passive="onTouchMove"
      @touchstart.passive="onTouchMove"
    >
      <rect x="0" y="0" width="760" height="460" fill="transparent" />

      <rect x="110" y="145" width="170" height="265" rx="6" fill="#6c54f6" />
      <rect x="260" y="190" width="132" height="220" rx="6" fill="#2a2b2f" />
      <path d="M366 260c0-45 37-82 82-82h45c45 0 82 37 82 82v150H366z" fill="#e2cb4f" />
      <path d="M84 410c0-76 62-138 138-138h52v138H84z" fill="#f29d67" />

      <path d="M452 152c18 3 34 14 44 30" fill="none" stroke="#e24444" stroke-width="6" stroke-linecap="round" />
      <path d="M454 153c28 4 48 20 60 41" fill="none" stroke="#43b556" stroke-width="6" stroke-linecap="round" />

      <g v-for="eye in eyes" :key="eye.id">
        <ellipse :cx="eye.cx" :cy="eye.cy" :rx="eye.r" :ry="getEyeRy(eye)" fill="#ffffff" />
        <circle :cx="getPupilX(eye)" :cy="getPupilY(eye)" :r="eye.pr" fill="#0a0a0a" />
      </g>

      <path
        :d="mood === 'alert' ? '196 238h26' : '178 238c6 7 12 10 19 10 7 0 13-3 19-10'"
        stroke="#242424"
        stroke-width="5"
        stroke-linecap="round"
        fill="none"
      />
      <path
        :d="mood === 'alert' ? '327 282h18' : '320 281c4 5 8 8 12 8 4 0 8-3 12-8'"
        stroke="#ececec"
        stroke-width="4"
        stroke-linecap="round"
        fill="none"
      />
      <path
        :d="mood === 'alert' ? '468 326h54' : '456 322c10 7 22 11 39 11 13 0 25-4 36-11'"
        stroke="#3a3934"
        stroke-width="5"
        stroke-linecap="round"
        fill="none"
      />
      <path
        :d="mood === 'alert' ? '166 348h60' : '178 344c8 9 18 13 29 13 11 0 21-4 29-13'"
        fill="none"
        stroke="#3a2d2a"
        stroke-width="5"
        stroke-linecap="round"
      />
      <path
        v-if="mood === 'alert'"
        d="438 238h22"
        stroke="#433d33"
        stroke-width="4"
        stroke-linecap="round"
      />
      <path
        v-if="mood === 'alert'"
        d="496 238h22"
        stroke="#433d33"
        stroke-width="4"
        stroke-linecap="round"
      />
    </svg>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'

defineProps({
  mood: {
    type: String,
    default: 'idle'
  }
})

const containerRef = ref(null)
const eyeOpenRatio = ref(1)
let blinkTimer = null
let blinkRecoverTimer = null

const pointer = reactive({
  x: 380,
  y: 230
})

const eyes = [
  { id: 'p-l', cx: 172, cy: 206, r: 15, pr: 5 },
  { id: 'p-r', cx: 222, cy: 206, r: 15, pr: 5 },
  { id: 'b-l', cx: 304, cy: 240, r: 15, pr: 5 },
  { id: 'b-r', cx: 349, cy: 240, r: 15, pr: 5 },
  { id: 'y-l', cx: 452, cy: 258, r: 16, pr: 6 },
  { id: 'y-r', cx: 505, cy: 258, r: 16, pr: 6 },
  { id: 'o-l', cx: 164, cy: 322, r: 15, pr: 5 },
  { id: 'o-r', cx: 214, cy: 322, r: 15, pr: 5 }
]

const getBlinkInterval = () => 1800 + Math.random() * 2600

const scheduleBlink = () => {
  blinkTimer = setTimeout(() => {
    eyeOpenRatio.value = 0.12
    blinkRecoverTimer = setTimeout(() => {
      eyeOpenRatio.value = 1
      scheduleBlink()
    }, 110 + Math.random() * 80)
  }, getBlinkInterval())
}

const toSvgPointer = (clientX, clientY) => {
  if (!containerRef.value) return
  const rect = containerRef.value.getBoundingClientRect()
  if (!rect.width || !rect.height) return

  const x = ((clientX - rect.left) / rect.width) * 760
  const y = ((clientY - rect.top) / rect.height) * 460

  pointer.x = Math.max(0, Math.min(760, x))
  pointer.y = Math.max(0, Math.min(460, y))
}

const onPointerMove = (event) => {
  toSvgPointer(event.clientX, event.clientY)
}

const onTouchMove = (event) => {
  const touch = event.touches?.[0]
  if (!touch) return
  toSvgPointer(touch.clientX, touch.clientY)
}

const updateFromWindowMouse = (event) => {
  toSvgPointer(event.clientX, event.clientY)
}

const updateFromWindowTouch = (event) => {
  const touch = event.touches?.[0]
  if (!touch) return
  toSvgPointer(touch.clientX, touch.clientY)
}

const getPupilOffset = (eye) => {
  const dx = pointer.x - eye.cx
  const dy = pointer.y - eye.cy
  const distance = Math.hypot(dx, dy) || 1
  const maxOffset = Math.max(0, eye.r - eye.pr - 2) * (0.8 + eyeOpenRatio.value * 0.2)
  const ratio = Math.min(1, maxOffset / distance)

  return {
    x: dx * ratio,
    y: dy * ratio
  }
}

const getPupilX = (eye) => eye.cx + getPupilOffset(eye).x
const getPupilY = (eye) => eye.cy + getPupilOffset(eye).y
const getEyeRy = (eye) => Math.max(eye.r * 0.14, eye.r * eyeOpenRatio.value)

onMounted(() => {
  window.addEventListener('mousemove', updateFromWindowMouse)
  window.addEventListener('touchmove', updateFromWindowTouch, { passive: true })
  scheduleBlink()
})

onBeforeUnmount(() => {
  window.removeEventListener('mousemove', updateFromWindowMouse)
  window.removeEventListener('touchmove', updateFromWindowTouch)
  if (blinkTimer) {
    clearTimeout(blinkTimer)
  }
  if (blinkRecoverTimer) {
    clearTimeout(blinkRecoverTimer)
  }
})
</script>

<style scoped>
.mascot-wrapper {
  width: 100%;
  height: 100%;
  pointer-events: auto;
  filter: drop-shadow(0 18px 28px rgba(0, 0, 0, 0.28));
}

.mascot-svg {
  width: 100%;
  height: 100%;
}

.mood-smile {
  transform: translateY(-2px);
}

.mood-alert {
  transform: translateY(1px);
}
</style>
