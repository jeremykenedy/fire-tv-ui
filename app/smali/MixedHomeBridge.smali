.class public final Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;
.field public static widgets:Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;

.field private static revision:LN/g0;
.field private static final focus:Ljava/util/Map;
.method public constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public run()V
    .locals 0
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->refresh()V
    return-void
.end method
.method static constructor <clinit>()V
    .locals 2
    const/4 v0, 0x0
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v0
    sget-object v1, LN/T;->l:LN/T;
    invoke-static {v0, v1}, LN/d;->M(Ljava/lang/Object;LN/I0;)LN/g0;
    move-result-object v0
    sput-object v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->revision:LN/g0;
    new-instance v0, Ljava/util/HashMap;
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
    sput-object v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->focus:Ljava/util/Map;
    return-void
.end method
.method public static observe()V
    .locals 1
    sget-object v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->revision:LN/g0;
    invoke-virtual {v0}, LN/g0;->getValue()Ljava/lang/Object;
    return-void
.end method
.method public static refresh()V
    .locals 2
    sget-object v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->revision:LN/g0;
    invoke-virtual {v0}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Ljava/lang/Integer;
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I
    move-result v1
    add-int/lit8 v1, v1, 0x1
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-virtual {v0, v1}, LN/g0;->setValue(Ljava/lang/Object;)V
    return-void
.end method

.method public static clear()V
    .locals 1
    const/4 v0, 0x0
    sput-object v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->widgets:Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;
    return-void
.end method

.method public static widgetsEnabled(Z)Z
    .locals 1
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->enabled()Z
    move-result v0
    or-int/2addr p0, v0
    return p0
.end method

.method public static attach(LQ3/D2;)V
    .locals 1
    sget-object v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->widgets:Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;
    iput-object v0, p0, LQ3/D2;->widgets:Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;
    return-void
.end method

.method public static slots(Ljava/util/List;)Ljava/util/List;
    .locals 7
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->observe()V
    invoke-interface {p0}, Ljava/util/List;->size()I
    move-result v0
    new-array v1, v0, [Ljava/lang/String;
    const/4 v2, 0x0
    :next
    if-ge v2, v0, :done
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, LQ3/S8;
    iget-object v4, v3, LQ3/S8;->c:Ljava/lang/String;
    iget-wide v5, v3, LQ3/S8;->h:J
    invoke-static {v4, v5, v6}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->feedKey(Ljava/lang/String;J)Ljava/lang/String;
    move-result-object v4
    aput-object v4, v1, v2
    add-int/lit8 v2, v2, 0x1
    goto :next
    :done
    invoke-static {v1}, Lcom/jeremykenedy/firetv/ui/HomeContentOrder;->slots([Ljava/lang/String;)Ljava/util/List;
    move-result-object v0
    return-object v0
.end method

.method public static destroyed()V
    .locals 1
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->clear()V
    sget-object v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->focus:Ljava/util/Map;
    invoke-interface {v0}, Ljava/util/Map;->clear()V
    return-void
.end method

.method public static requesters(Ljava/util/List;)Ljava/util/List;
    .locals 7
    sget-object v0, Lcom/jeremykenedy/firetv/ui/MixedHomeBridge;->focus:Ljava/util/Map;
    new-instance v6, Ljava/util/HashSet;
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V
    new-instance v1, Ljava/util/ArrayList;
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v2
    :next_requester
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z
    move-result v3
    if-eqz v3, :requesters_ready
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Lcom/jeremykenedy/firetv/ui/HomeContentSlot;
    iget-object v3, v3, Lcom/jeremykenedy/firetv/ui/HomeContentSlot;->key:Ljava/lang/String;
    invoke-interface {v6, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, Ljava/lang/ref/WeakReference;
    const/4 v5, 0x0
    if-eqz v4, :requester_missing
    invoke-virtual {v4}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v5
    check-cast v5, Le0/p;
    :requester_missing
    if-nez v5, :requester_found
    new-instance v5, Le0/p;
    invoke-direct {v5}, Le0/p;-><init>()V
    new-instance v4, Ljava/lang/ref/WeakReference;
    invoke-direct {v4, v5}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    invoke-interface {v0, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :requester_found
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    goto :next_requester
    :requesters_ready
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;
    move-result-object v0
    invoke-interface {v0, v6}, Ljava/util/Set;->retainAll(Ljava/util/Collection;)Z
    return-object v1
.end method
