package gemmini

import org.chipsalliance.cde.config.{Config, Parameters}
import freechips.rocketchip.tile.BuildRoCC
import freechips.rocketchip.diplomacy.LazyModule
import freechips.rocketchip.subsystem.SystemBusKey

/** Gemmini SPM/ACC 튠 믹스인
  * - SPM/ACC 용량/뱅크/포트만 수정
  * - dma_buswidth는 SoC SystemBus와 자동 동기화(일치)해서 안전
  * - dma_maxbytes(=캐시라인)는 손대지 않음
  */
class WithGemminiSpAccTuning(
  spKB: Int,             // SPM capacity in KiB (예: 512)
  spBanks: Int,          // SPM banks          (예: 8)
  spSinglePorted: Boolean, // true=single, false=dual

  accKB: Int,            // ACC capacity in KiB (예: 256)
  accBanks: Int,         // ACC banks           (예: 4)
  accSinglePorted: Boolean, // true=single, false=dual
  accSubBanks: Int = -1      // accSinglePorted=true일 때 2 또는 4 권장, 아니면 -1
) extends Config((site, here, up) => {
  case BuildRoCC => up(BuildRoCC) ++ Seq( (p: Parameters) => {
    implicit val q = p

    // SystemBus beat 폭과 자동 동기화 -> Gemmini dma_buswidth는 항상 SoC와 동일
    val sysbusBits = p(SystemBusKey).beatBytes * 8

    val tuned = GemminiConfigs.defaultConfig.copy(
      // ---- SPM ----
      sp_capacity     = CapacityInKilobytes(spKB),
      sp_banks        = spBanks,
      sp_singleported = spSinglePorted,

      // ---- ACC ----
      acc_capacity     = CapacityInKilobytes(accKB),
      acc_banks        = accBanks,
      acc_singleported = accSinglePorted,
      acc_sub_banks    = accSubBanks,

      // ---- DMA (자동 동기화) ----
      dma_buswidth     = sysbusBits
      // dma_maxbytes는 그대로(기본 64B) 유지
    )

    LazyModule(new Gemmini(tuned))
  })
})
