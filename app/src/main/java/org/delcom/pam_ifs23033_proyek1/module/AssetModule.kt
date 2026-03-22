package org.delcom.pam_ifs23033_proyek1.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_ifs23033_proyek1.network.assets.service.IAssetAppContainer
import org.delcom.pam_ifs23033_proyek1.network.assets.service.IAssetRepository
import org.delcom.pam_ifs23033_proyek1.network.assets.service.AssetAppContainer

@Module
@InstallIn(SingletonComponent::class)
object AssetModule {
    @Provides
    fun provideAssetContainer(): IAssetAppContainer = AssetAppContainer()

    @Provides
    fun provideAssetRepository(container: IAssetAppContainer): IAssetRepository = container.repository
}