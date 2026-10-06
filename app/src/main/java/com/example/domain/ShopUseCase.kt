package com.example.domain

import com.example.data.UserProgress
import kotlin.random.Random

/** Chính sách Shop cục bộ cho Khách; tài khoản đăng nhập được server xác nhận. */
class ShopUseCase(private val random: Random = Random.Default, private val now: () -> Long = System::currentTimeMillis) {
    fun purchase(p: UserProgress, product: String): UserProgress {
        val cost=when(product){"heart"->15;"refill"->100;"chest"->30;"freeze"->50;"booster"->45;else->error("Sản phẩm không hợp lệ.")}
        check(p.gems>=cost){"Không đủ Gems."}
        check(product !in listOf("heart","refill") || p.hearts<10){"Tim đã đầy."}
        check(product!="freeze" || p.streakFreezeCount<2){"Đã có tối đa 2 Freeze."}
        var result=p.copy(gems=p.gems-cost)
        result=when(product){
            "heart"->result.copy(hearts=p.hearts+1)
            "refill"->result.copy(hearts=10)
            "freeze"->result.copy(streakFreezeCount=p.streakFreezeCount+1)
            "booster"->result.copy(doubleXpEndTimeMillis=maxOf(now(),p.doubleXpEndTimeMillis)+900000)
            "chest"->when(random.nextInt(100)){
                in 0..39->result.copy(xp=p.xp+random.nextInt(15,60))
                in 40..74->result.copy(gems=result.gems+random.nextInt(20,50))
                else->result.copy(hearts=minOf(10,p.hearts+random.nextInt(1,4)))
            }
            else->result
        }
        return if(result.hearts==10)result.copy(lastHeartLostTimeMillis=0)else result
    }
}
