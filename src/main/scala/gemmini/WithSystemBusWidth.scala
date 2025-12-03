package gemmini

import freechips.rocketchip.subsystem.SystemBusKey
import org.chipsalliance.cde.config.Config

// bits 단위 입력: 예) 256 -> beatBytes = 32
class WithSystemBusWidthBits(bits: Int) extends Config((site, here, up) => {
  case SystemBusKey => up(SystemBusKey, site).copy(beatBytes = bits/8)
})

// bytes 단위가 편하면 이걸 써도 됨
class WithSystemBusWidthBytes(bytes: Int) extends Config((site, here, up) => {
  case SystemBusKey => up(SystemBusKey, site).copy(beatBytes = bytes)
})
