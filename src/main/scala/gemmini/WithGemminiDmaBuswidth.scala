package gemmini

import org.chipsalliance.cde.config.{Config, Parameters}
import freechips.rocketchip.tile.BuildRoCC
import freechips.rocketchip.diplomacy.LazyModule

// Gemmini의 dma_buswidth만 바꿔서 주입
class WithGemminiDmaBuswidthBits(bits: Int) extends Config((site, here, up) => {
  case BuildRoCC => up(BuildRoCC) ++ Seq( (p: Parameters) => {
    implicit val q = p
    val tuned = GemminiConfigs.defaultConfig.copy(dma_buswidth = bits)
    val gemmini = LazyModule(new Gemmini(tuned))
    gemmini
  })
})
