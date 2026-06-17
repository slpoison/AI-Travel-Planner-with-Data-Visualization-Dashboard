<template>
  <canvas ref="canvas" class="ai-particle"></canvas>
</template>

<script>
export default {
  name: 'AIParticle',
  props: {
    status: {
      type: String,
      default: 'idle',
      validator: value => ['idle', 'listening', 'thinking', 'speaking'].includes(value)
    },
    size: {
      type: Number,
      default: 200
    }
  },
  data() {
    return {
      particles: [],
      animationId: null,
      canvas: null,
      ctx: null,
      centerX: 0,
      centerY: 0
    }
  },
  watch: {
    status: {
      handler(newStatus) {
        this.initParticles()
      },
      immediate: true
    }
  },
  mounted() {
    this.initCanvas()
    this.animate()
  },
  beforeDestroy() {
    if (this.animationId) {
      cancelAnimationFrame(this.animationId)
    }
  },
  methods: {
    initCanvas() {
      this.canvas = this.$refs.canvas
      this.ctx = this.canvas.getContext('2d')
      this.resizeCanvas()
      window.addEventListener('resize', this.resizeCanvas)
    },

    resizeCanvas() {
      const size = this.size
      this.canvas.width = size
      this.canvas.height = size
      this.centerX = size / 2
      this.centerY = size / 2
      this.initParticles()
    },

    initParticles() {
      const count = this.status === 'idle' ? 30 : 50
      this.particles = []

      for (let i = 0; i < count; i++) {
        this.particles.push(this.createParticle())
      }
    },

    createParticle() {
      const angle = Math.random() * Math.PI * 2
      const radius = Math.random() * (this.size / 4)

      return {
        x: this.centerX + Math.cos(angle) * radius,
        y: this.centerY + Math.sin(angle) * radius,
        vx: (Math.random() - 0.5) * 2,
        vy: (Math.random() - 0.5) * 2,
        radius: Math.random() * 3 + 1,
        alpha: Math.random() * 0.5 + 0.5,
        targetAlpha: 0.8,
        pulseSpeed: Math.random() * 0.02 + 0.01,
        pulsePhase: Math.random() * Math.PI * 2
      }
    },

    animate() {
      if (!this.ctx) return

      this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height)

      this.particles.forEach((particle, index) => {
        this.updateParticle(particle)
        this.drawParticle(particle)
      })

      this.drawConnections()

      this.animationId = requestAnimationFrame(this.animate)
    },

    updateParticle(particle) {
      switch (this.status) {
        case 'idle':
          this.updateIdleParticle(particle)
          break
        case 'listening':
          this.updateListeningParticle(particle)
          break
        case 'thinking':
          this.updateThinkingParticle(particle)
          break
        case 'speaking':
          this.updateSpeakingParticle(particle)
          break
      }
    },

    updateIdleParticle(particle) {
      const dx = this.centerX - particle.x
      const dy = this.centerY - particle.y
      const distance = Math.sqrt(dx * dx + dy * dy)

      particle.x += dx * 0.01
      particle.y += dy * 0.01

      particle.pulsePhase += particle.pulseSpeed
      particle.alpha = particle.targetAlpha * (0.5 + 0.5 * Math.sin(particle.pulsePhase))

      if (distance < 5) {
        const angle = Math.random() * Math.PI * 2
        const newRadius = Math.random() * (this.size / 4)
        particle.x = this.centerX + Math.cos(angle) * newRadius
        particle.y = this.centerY + Math.sin(angle) * newRadius
      }
    },

    updateListeningParticle(particle) {
      const time = Date.now() * 0.003
      const radiationSpeed = 2

      particle.radius = Math.abs(Math.sin(time + particle.pulsePhase)) * 4 + 2
      particle.alpha = Math.abs(Math.sin(time + particle.pulsePhase)) * 0.8

      const dx = particle.x - this.centerX
      const dy = particle.y - this.centerY
      const distance = Math.sqrt(dx * dx + dy * dy)

      if (distance > this.size / 2) {
        const angle = Math.atan2(dy, dx)
        particle.x = this.centerX + Math.cos(angle) * 10
        particle.y = this.centerY + Math.sin(angle) * 10
      } else {
        particle.x += dx * 0.02 * radiationSpeed
        particle.y += dy * 0.02 * radiationSpeed
      }
    },

    updateThinkingParticle(particle) {
      const time = Date.now() * 0.005

      particle.x += particle.vx * 3
      particle.y += particle.vy * 3

      if (particle.x < 0 || particle.x > this.canvas.width) particle.vx *= -1
      if (particle.y < 0 || particle.y > this.canvas.height) particle.vy *= -1

      particle.pulsePhase += 0.05
      particle.alpha = 0.5 + Math.sin(time + particle.pulsePhase) * 0.3

      particle.radius = 2 + Math.sin(time * 2) * 1.5
    },

    updateSpeakingParticle(particle) {
      const time = Date.now() * 0.004

      particle.x += Math.sin(time + particle.pulsePhase) * 3
      particle.y += Math.cos(time + particle.pulsePhase) * 3

      const dx = particle.x - this.centerX
      const dy = particle.y - this.centerY
      const distance = Math.sqrt(dx * dx + dy * dy)

      if (distance > this.size / 3) {
        const angle = Math.atan2(dy, dx)
        particle.x = this.centerX + Math.cos(angle) * (this.size / 4)
        particle.y = this.centerY + Math.sin(angle) * (this.size / 4)
      }

      particle.alpha = 0.6 + Math.sin(time * 2) * 0.2
      particle.radius = 3 + Math.sin(time) * 1.5
    },

    drawParticle(particle) {
      const gradient = this.ctx.createRadialGradient(
        particle.x, particle.y, 0,
        particle.x, particle.y, particle.radius * 2
      )

      const color = this.getParticleColor(particle)
      gradient.addColorStop(0, color)
      gradient.addColorStop(1, 'transparent')

      this.ctx.beginPath()
      this.ctx.arc(particle.x, particle.y, particle.radius * 2, 0, Math.PI * 2)
      this.ctx.fillStyle = gradient
      this.ctx.globalAlpha = particle.alpha
      this.ctx.fill()
      this.ctx.globalAlpha = 1
    },

    getParticleColor(particle) {
      switch (this.status) {
        case 'idle':
          return 'rgba(64, 158, 255, 1)'
        case 'listening':
          return 'rgba(103, 194, 58, 1)'
        case 'thinking':
          return 'rgba(230, 162, 60, 1)'
        case 'speaking':
          return 'rgba(245, 108, 108, 1)'
        default:
          return 'rgba(64, 158, 255, 1)'
      }
    },

    drawConnections() {
      if (this.status !== 'idle' && this.status !== 'listening') return

      const maxDistance = this.size / 4

      for (let i = 0; i < this.particles.length; i++) {
        for (let j = i + 1; j < this.particles.length; j++) {
          const p1 = this.particles[i]
          const p2 = this.particles[j]
          const dx = p1.x - p2.x
          const dy = p1.y - p2.y
          const distance = Math.sqrt(dx * dx + dy * dy)

          if (distance < maxDistance) {
            const alpha = (1 - distance / maxDistance) * 0.3
            this.ctx.beginPath()
            this.ctx.moveTo(p1.x, p1.y)
            this.ctx.lineTo(p2.x, p2.y)
            this.ctx.strokeStyle = `rgba(64, 158, 255, ${alpha})`
            this.ctx.lineWidth = 0.5
            this.ctx.stroke()
          }
        }
      }
    }
  }
}
</script>

<style scoped>
.ai-particle {
  display: block;
}
</style>
