.class public final Lcom/jeremykenedy/firetv/ui/StatusWeatherAction;
.super Ljava/lang/Object;
.implements Ln4/a;
.implements Landroid/content/DialogInterface$OnClickListener;

.field private final city:Ljava/lang/String;
.field private final search:Ln4/a;
.field private final remove:Ln4/a;

.method public constructor <init>(Ljava/lang/String;Ln4/a;Ln4/a;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lcom/jeremykenedy/firetv/ui/StatusWeatherAction;->city:Ljava/lang/String;
    iput-object p2, p0, Lcom/jeremykenedy/firetv/ui/StatusWeatherAction;->search:Ln4/a;
    iput-object p3, p0, Lcom/jeremykenedy/firetv/ui/StatusWeatherAction;->remove:Ln4/a;
    return-void
.end method

.method public a()Ljava/lang/Object;
    .locals 1
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/StatusWeatherAction;->city:Ljava/lang/String;
    invoke-static {v0, p0}, Lcom/jeremykenedy/firetv/ui/StatusWeather;->open(Ljava/lang/String;Landroid/content/DialogInterface$OnClickListener;)V
    sget-object v0, Lb4/n;->a:Lb4/n;
    return-object v0
.end method

.method public onClick(Landroid/content/DialogInterface;I)V
    .locals 1
    if-nez p2, :remove
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/StatusWeatherAction;->search:Ln4/a;
    goto :run
    :remove
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/StatusWeatherAction;->remove:Ln4/a;
    :run
    invoke-interface {v0}, Ln4/a;->a()Ljava/lang/Object;
    return-void
.end method
