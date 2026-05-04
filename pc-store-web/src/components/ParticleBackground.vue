<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref<HTMLCanvasElement | null>(null)
let animationId = 0
let mouse = { x: -1000, y: -1000 }

interface Particle {
  x: number
  y: number
  vx: number
  vy: number
  radius: number
}

onMounted(() => {
  const canvas = canvasRef.value!
  const ctx = canvas.getContext('2d')!
  let particles: Particle[] = []

  function resize() {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
    initParticles()
  }

  function initParticles() {
    const count = Math.floor((canvas.width * canvas.height) / 18000)
    particles = Array.from({ length: Math.min(count, 120) }, () => ({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      vx: (Math.random() - 0.5) * 0.4,
      vy: (Math.random() - 0.5) * 0.4,
      radius: Math.random() * 1.5 + 0.5,
    }))
  }

  function draw() {
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    const mouseRadius = 150
    const linkDistance = 120

    for (let i = 0; i < particles.length; i++) {
      const p = particles[i]

      // Update position
      p.x += p.vx
      p.y += p.vy

      // Bounce off edges
      if (p.x < 0 || p.x > canvas.width) p.vx *= -1
      if (p.y < 0 || p.y > canvas.height) p.vy *= -1

      // Mouse interaction - push particles away gently, pull lines
      const dxM = p.x - mouse.x
      const dyM = p.y - mouse.y
      const distM = Math.sqrt(dxM * dxM + dyM * dyM)

      if (distM < mouseRadius) {
        const force = (mouseRadius - distM) / mouseRadius * 0.02
        p.vx += dxM * force
        p.vy += dyM * force
      }

      // Dampen velocity
      p.vx *= 0.99
      p.vy *= 0.99

      // Draw particle
      ctx.beginPath()
      ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2)
      ctx.fillStyle = 'rgba(148, 180, 220, 0.7)'
      ctx.fill()

      // Draw lines between nearby particles
      for (let j = i + 1; j < particles.length; j++) {
        const p2 = particles[j]
        const dx = p.x - p2.x
        const dy = p.y - p2.y
        const dist = Math.sqrt(dx * dx + dy * dy)

        if (dist < linkDistance) {
          const opacity = (1 - dist / linkDistance) * 0.15
          ctx.beginPath()
          ctx.moveTo(p.x, p.y)
          ctx.lineTo(p2.x, p2.y)
          ctx.strokeStyle = `rgba(100, 160, 240, ${opacity})`
          ctx.lineWidth = 0.7
          ctx.stroke()
        }
      }

      // Draw lines from particle to mouse
      if (distM < mouseRadius * 1.5) {
        const opacity = (1 - distM / (mouseRadius * 1.5)) * 0.5
        ctx.beginPath()
        ctx.moveTo(p.x, p.y)
        ctx.lineTo(mouse.x, mouse.y)
        ctx.strokeStyle = `rgba(96, 165, 250, ${opacity})`
        ctx.lineWidth = 1
        ctx.stroke()
      }
    }

    // Draw mouse glow
    if (mouse.x > 0 && mouse.y > 0) {
      const gradient = ctx.createRadialGradient(mouse.x, mouse.y, 0, mouse.x, mouse.y, 80)
      gradient.addColorStop(0, 'rgba(59, 130, 246, 0.15)')
      gradient.addColorStop(1, 'transparent')
      ctx.fillStyle = gradient
      ctx.fillRect(mouse.x - 80, mouse.y - 80, 160, 160)
    }

    animationId = requestAnimationFrame(draw)
  }

  function onMouseMove(e: MouseEvent) {
    mouse.x = e.clientX
    mouse.y = e.clientY
  }

  function onMouseLeave() {
    mouse.x = -1000
    mouse.y = -1000
  }

  window.addEventListener('resize', resize)
  window.addEventListener('mousemove', onMouseMove)
  window.addEventListener('mouseleave', onMouseLeave)

  resize()
  draw()

  onUnmounted(() => {
    cancelAnimationFrame(animationId)
    window.removeEventListener('resize', resize)
    window.removeEventListener('mousemove', onMouseMove)
    window.removeEventListener('mouseleave', onMouseLeave)
  })
})
</script>

<template>
  <canvas ref="canvasRef" class="particle-canvas" />
</template>

<style scoped>
.particle-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: -1;
  pointer-events: none;
}
</style>
