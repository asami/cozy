package org.goldenport.cncf.testutil

import org.goldenport.Consequence
import org.goldenport.cncf.component.{Component, ComponentEventDomain, ComponentId, ComponentInstanceId}
import org.goldenport.cncf.context.ExecutionContext
import org.goldenport.cncf.datastore.{ComponentDataStore, DataStore}
import org.goldenport.cncf.entity.{EntityRevisionBinding, EntityRevisionRepresentation}
import org.goldenport.cncf.event.ManagedEventHistory
import org.goldenport.cncf.subsystem.{ComponentEventDomainConstruction, Subsystem}
import org.simplemodeling.model.datatype.{EntityCollectionId, EntityId}

/** Test-only access to the real managed domain and its authorized reader. */
object SalesOrderEventFixture {
  def domain(componentId: ComponentId, root: EntityCollectionId): ComponentEventDomain = {
    def _stream_(name: String) = DataStore.CollectionId.EntityStore(EntityCollectionId("test", "salesorder", name))
    ComponentEventDomain.createC(ComponentInstanceId.default(componentId), "application", "fixture-epoch",
      Vector(ComponentEventDomain.Root(DataStore.CollectionId.EntityStore(root),
        EntityRevisionBinding(EntityRevisionRepresentation.Embedded))),
      _stream_("cursor"), _stream_("events"), _stream_("index"), _stream_("receipts")).TAKE
  }

  def construct[A](domain: ComponentEventDomain)(body: => A): A =
    ComponentEventDomainConstruction.withDomains(Vector(domain))(body)

  def initialize(subsystem: Subsystem, domain: ComponentEventDomain, caller: ExecutionContext): Consequence[Unit] =
    subsystem.componentEventDomainStorageC(domain.owner, install = true)(using caller).map(_ => ())

  def history(subsystem: Subsystem, component: Component, domain: ComponentEventDomain,
    root: EntityId, caller: ExecutionContext): Consequence[ManagedEventHistory.Snapshot] =
    subsystem._with_managed_datastore_lease_c { _ =>
      val environment = ComponentDataStore.componentEnvironment(Some(component), caller.runtime.resolvedParameters)
      val request = ComponentDataStore.Request.forComponent(component.componentId, domain.storeName)
      subsystem.resolveManagedComponentDataStoreC(environment, request).flatMap { store =>
        ExecutionContext.withManagedDataStoreC(caller, store) { scoped =>
          subsystem.readComponentAggregateHistoryC(component, root,
            Vector("salesOrderLineQuantityChanged"), 20)(using scoped)
        }
      }
    }
}
