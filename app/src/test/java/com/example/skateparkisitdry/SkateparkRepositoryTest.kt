package com.example.skateparkisitdry

import com.example.skateparkisitdry.data.InMemorySkateparkRepository
import com.example.skateparkisitdry.data.testParks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class SkateparkRepositoryTest {
    // Two distinct skateparks
    private val parkA = testParks.first().copy(id = "parkA", name = "Park A")
    private val parkB = testParks.first().copy(id = "parkB", name = "Park B")

    // New repo for each test so no leak between tests
    private val repository = InMemorySkateparkRepository(source = listOf(parkA, parkB))

    @Test
    fun findParkById(){
        //assertSame checks same exact object and not copy
        assertSame(parkA, repository.park("parkA"))
        assertSame(parkB, repository.park("parkB"))

    }

    @Test
    fun returnNullWhenNoId(){
        assertNull(repository.park("empty-id"))
    }

    @Test
    fun nothingSelectedByDefault(){ // No value until assigned
        assertNull(repository.selectedParkId.value)
    }

    @Test
    fun selectParkShowsId(){ // select park actually shows chosen id
        repository.selectPark("parkA")

        assertEquals("parkA", repository.selectedParkId.value)
    }

    @Test
    fun selectParkActuallyChanges() {
        repository.selectPark("parkA") // Check is A first then change and check if B
        assertEquals("parkA", repository.selectedParkId.value)

        repository.selectPark("parkB")
        assertEquals("parkB", repository.selectedParkId.value)

    }

    @Test
    fun selectUnknownParkFails(){ // Throws error if park is unknown
        assertThrows(IllegalArgumentException::class.java){
            repository.selectPark("unknownPark")
        }
    }
}